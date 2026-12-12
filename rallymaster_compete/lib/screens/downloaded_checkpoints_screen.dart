import 'dart:async';
import 'dart:convert';
import 'dart:math' as math;

import 'package:material_ui/material_ui.dart';
import 'package:geolocator/geolocator.dart';
import 'package:rally_lib/rally_lib.dart';
import 'package:rallymaster_ui/rallymaster_ui.dart';
import 'package:wakelock_plus/wakelock_plus.dart';

import '../models/checkpoint_crossing.dart';
import '../models/checkpoint_score.dart';
import '../models/competition_checkpoint.dart';
import '../models/competition_route_package.dart';
import '../models/competition_session.dart';
import '../models/discovered_rally.dart';
import '../models/time_allowance.dart';
import '../models/pending_result_submission.dart';
import '../models/pending_sos.dart';
import '../services/competition_api_client.dart';
import '../services/checkpoint_crossing_store.dart';
import '../services/checkpoint_detection_service.dart';
import '../services/checkpoint_scoring_service.dart';
import '../services/competition_device_credential_store.dart';
import '../services/competition_device_identity.dart';
import '../services/competition_session_store.dart';
import 'scoreboard_screen.dart';
import '../services/time_allowance_store.dart';
import '../services/result_submission_queue.dart';
import '../services/sos_queue.dart';
import '../widgets/rallymaster_compete_about_dialog.dart';
import '../widgets/precision_drive_calibration_gate.dart';
import 'backup_pairing_screens.dart';

/// Temporary diagnostic UI for verifying a registered device can download its
/// checkpoint plan. The download API itself is part of the scoring workflow.
class DownloadedCheckpointsScreen extends StatefulWidget {
  const DownloadedCheckpointsScreen({
    super.key,
    required this.rally,
    required this.route,
    required this.carNumber,
    this.entryId,
    this.deviceRole = 'PRIMARY',
    this.initialSession,
    this.scoringMode = false,
  });

  final DiscoveredRally rally;
  final DiscoveredRoute route;
  final int carNumber;
  final int? entryId;
  final String deviceRole;
  final CompetitionSession? initialSession;

  /// The downloaded-checkpoints presentation remains available as an
  /// engineering diagnostic. Normal competition navigation uses the focused
  /// scoring presentation instead.
  final bool scoringMode;

  @override
  State<DownloadedCheckpointsScreen> createState() =>
      _DownloadedCheckpointsScreenState();
}

class _DownloadedCheckpointsScreenState
    extends State<DownloadedCheckpointsScreen>
    with WidgetsBindingObserver {
  final _apiClient = CompetitionApiClient();
  final _crossingStore = CheckpointCrossingStore();
  final _timeAllowanceStore = TimeAllowanceStore();
  final _sessionStore = CompetitionSessionStore();
  final _resultQueue = ResultSubmissionQueue();
  final _sosQueue = SosQueue();
  final _competitionAlerts = CompetitionAlertService();
  final _scoringService = const CheckpointScoringService();
  late final SensorFusionService _sensorFusion;
  late final DateTime _sessionStartedAt;
  late final String _runId;
  Timer? _rallyClockTimer;
  Timer? _submissionRetryTimer;
  DateTime? _lastLiveLocationReport;
  final Set<String> _seenSosResponses = <String>{};
  final Set<int> _seenInformationAlertIds = <int>{};
  final Set<int> _showingRequiredAlertIds = <int>{};
  Position? _lastPosition;
  final _completedCheckpointController = ScrollController();
  List<CompetitionCheckpoint>? _checkpoints;
  CompetitionRoutePackage? _routePackage;
  CheckpointDetectionService? _detector;
  Map<int, CheckpointCrossing> _crossings = {};
  List<TimeAllowance> _allowances = const [];
  Map<int, CheckpointScore> _scores = const {};
  List<PendingResultSubmission> _pendingResults = const [];
  List<PendingSos> _pendingSos = const [];
  String? _error;
  String? _detectionStatus;
  var _loading = true;
  var _uploadingTelemetry = false;
  var _submittingResults = false;
  String? _lastSubmissionError;
  var _calibrationRequestedAfterStart = false;
  var _routeCompleted = false;
  double? _gpsAccuracyMeters;
  var _rallyTime = '—';

  bool get _isBackupDevice => widget.deviceRole == 'BACKUP';

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    // A competitor must be able to see the live scoring screen while driving;
    // do not let the device auto-lock during an active route.
    WakelockPlus.enable();
    _sensorFusion = SensorFusionService()
      ..start()
      ..setEnabled(true)
      ..setLowSpeedAssistEnabled(true);
    _sensorFusion.orientation.addListener(_onPrecisionDriveOrientationChanged);
    _sessionStartedAt = widget.initialSession?.startedAt ?? DateTime.now();
    _runId =
        widget.initialSession?.runId ??
        DateTime.now().microsecondsSinceEpoch.toRadixString(36);
    _rallyClockTimer = Timer.periodic(const Duration(milliseconds: 200), (_) {
      final rallyTime = _formatRallyTime();
      if (mounted && rallyTime != _rallyTime) {
        setState(() => _rallyTime = rallyTime);
      }
    });
    // Connectivity can return without an app lifecycle transition. Keep the
    // on-device queue authoritative and retry it at a modest cadence rather
    // than requiring a network plugin or continuous reachability polling.
    if (!_isBackupDevice) {
      _submissionRetryTimer = Timer.periodic(const Duration(seconds: 15), (_) {
        unawaited(_submitPendingResults());
        unawaited(_submitPendingSos());
        unawaited(_pollSosStatus());
        unawaited(_pollRouteAlerts());
      });
      unawaited(_pollSosStatus());
      unawaited(_pollRouteAlerts());
    }
    unawaited(_loadPendingSos());
    _restoreOrDownload();
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    WakelockPlus.disable();
    _rallyClockTimer?.cancel();
    _submissionRetryTimer?.cancel();
    _completedCheckpointController.dispose();
    unawaited(_detector?.dispose() ?? Future.value());
    _sensorFusion.orientation.removeListener(
      _onPrecisionDriveOrientationChanged,
    );
    _sensorFusion.dispose();
    unawaited(_competitionAlerts.dispose());
    _apiClient.dispose();
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed && !_isBackupDevice) {
      unawaited(_submitPendingResults());
      unawaited(_submitPendingSos());
    }
  }

  Future<void> _restoreOrDownload() async {
    final savedPackage = widget.initialSession?.routePackage;
    if (savedPackage == null) {
      await _download();
      return;
    }
    await _loadPackage(savedPackage, restoring: true);
  }

  Future<void> _download() async {
    await _detector?.dispose();
    _detector = null;
    _calibrationRequestedAfterStart = false;
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final credential = await CompetitionDeviceCredentialStore.read();
      if (credential == null) throw const _CheckpointDownloadException();
      final routePackage = await _apiClient.downloadRoutePackage(
        routeId: widget.route.id,
        credential: credential,
      );
      await _loadPackage(routePackage);
    } on CompetitionApiException catch (error) {
      if (mounted) {
        setState(() {
          _error = error.statusCode == 401
              ? 'This device is not registered for the selected route.'
              : 'Unable to download checkpoints. Please try again.';
        });
      }
    } catch (_) {
      if (mounted) {
        setState(
          () => _error = 'Unable to download checkpoints. Please try again.',
        );
      }
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _loadPackage(
    CompetitionRoutePackage routePackage, {
    bool restoring = false,
  }) async {
    await _detector?.dispose();
    _detector = null;
    _calibrationRequestedAfterStart = false;
    if (mounted) {
      setState(() {
        _loading = true;
        _error = null;
      });
    }
    try {
      final checkpoints = routePackage.checkpoints;
      final crossings = await _crossingStore.load(widget.route.id, _runId);
      final allowances = await _timeAllowanceStore.load(
        widget.route.id,
        _runId,
      );
      final pendingResults = await _resultQueue.load(widget.route.id, _runId);
      if (!mounted) return;
      setState(() {
        _routePackage = routePackage;
        _checkpoints = checkpoints;
        _crossings = crossings;
        _allowances = allowances;
        _scores = _calculateScores(routePackage, crossings, allowances);
        _pendingResults = pendingResults;
        _routeCompleted =
            widget.initialSession?.routeCompleted == true ||
            _hasCompletedFinish(checkpoints, crossings);
        _detectionStatus = restoring
            ? 'Restoring checkpoint detection…'
            : 'Starting checkpoint detection…';
      });
      _scrollCompletedCheckpointsToEnd();
      await _persistActiveSession();
      unawaited(_submitPendingResults());
      if (_routeCompleted) {
        _sensorFusion.setEnabled(false);
        if (mounted) {
          setState(
            () => _detectionStatus = 'FINISH registered. Route complete.',
          );
        }
        return;
      }
      await _startDetection(
        checkpoints,
        crossings.values,
        routePackage.acquisitionRadiusMeters,
      );
      // START can be recorded on a previous app run. In that case, this new
      // SensorFusionService still needs calibration, but only after the
      // confirmed START crossing—not while a person is walking to it.
      if (_hasRegisteredStart(checkpoints, crossings)) {
        _requestCalibrationAfterStart();
      }
    } catch (_) {
      if (mounted) {
        setState(
          () => _error = restoring
              ? 'Unable to restore the saved route. Start a new route instead.'
              : 'Unable to prepare checkpoint detection. Please try again.',
        );
      }
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _persistActiveSession() {
    final routePackage = _routePackage;
    if (routePackage == null) return Future.value();
    return _sessionStore.save(
      CompetitionSession(
        rally: widget.rally,
        route: widget.route,
        carNumber: widget.carNumber,
        entryId: widget.entryId,
        deviceRole: widget.deviceRole,
        routePackage: routePackage,
        runId: _runId,
        startedAt: _sessionStartedAt,
        lastActiveAt: DateTime.now(),
        startConfirmed:
            widget.initialSession?.startConfirmed == true ||
            _hasRegisteredStart(_checkpoints ?? const [], _crossings),
        routeCompleted:
            _routeCompleted ||
            _hasCompletedFinish(_checkpoints ?? const [], _crossings),
      ),
    );
  }

  Future<void> _startDetection(
    List<CompetitionCheckpoint> checkpoints,
    Iterable<CheckpointCrossing> crossings,
    double acquisitionRadiusMeters,
  ) async {
    final detector = CheckpointDetectionService(
      checkpoints: checkpoints,
      existingCrossings: crossings,
      onCrossing: _recordCrossing,
      onPredictedInterceptPassed: _playPredictedInterceptSound,
      sensorFusion: _sensorFusion,
      acquisitionRadiusMeters: acquisitionRadiusMeters,
      onGpsPosition: _onGpsPosition,
      onDetectionStatus: _onDetectionStatus,
    );
    _detector = detector;
    try {
      await detector.start();
      if (mounted && identical(_detector, detector)) {
        setState(() => _detectionStatus = 'Checkpoint detection active');
      }
    } on CheckpointDetectionException catch (error) {
      if (mounted && identical(_detector, detector)) {
        setState(() => _detectionStatus = error.message);
      }
    } catch (_) {
      if (mounted && identical(_detector, detector)) {
        setState(
          () => _detectionStatus = 'Unable to start checkpoint detection.',
        );
      }
    }
  }

  void _onGpsPosition(Position position) {
    if (!mounted) return;
    setState(() {
      _gpsAccuracyMeters = position.accuracy;
      _lastPosition = position;
    });
    _reportLiveLocation(position);
  }

  Future<void> _loadPendingSos() async {
    final values = await _sosQueue.load(widget.route.id, _runId);
    if (mounted) setState(() => _pendingSos = values);
    if (values.isNotEmpty) unawaited(_submitPendingSos());
  }

  Future<void> _requestSos() async {
    if (_isBackupDevice) return;
    final message = await _showSosDialog();
    if (message == null || !mounted) return;
    Position? position = _lastPosition;
    try {
      position ??= await Geolocator.getCurrentPosition(
        locationSettings: const LocationSettings(
          accuracy: LocationAccuracy.high,
        ),
      );
    } catch (_) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('SOS needs a current GPS location.')),
        );
      }
      return;
    }
    final now = DateTime.now();
    final sos = PendingSos(
      incidentId: 'sos-${now.microsecondsSinceEpoch.toRadixString(36)}',
      occurredAt: now,
      latitude: position.latitude,
      longitude: position.longitude,
      message: message.isEmpty ? null : message,
    );
    final values = [..._pendingSos, sos];
    setState(() => _pendingSos = values);
    await _sosQueue.save(widget.route.id, _runId, values);
    await _submitPendingSos();
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            _pendingSos.contains(sos)
                ? 'SOS saved and will be sent when connected.'
                : 'SOS sent to the RallyMaster.',
          ),
        ),
      );
    }
  }

  Future<String?> _showSosDialog() async {
    final controller = TextEditingController();
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Request SOS assistance?'),
        content: TextField(
          controller: controller,
          maxLength: 500,
          maxLines: 3,
          decoration: const InputDecoration(
            labelText: 'Message (optional)',
            hintText: 'Describe the assistance you need',
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(dialogContext).pop(false),
            child: const Text('Cancel'),
          ),
          FilledButton.icon(
            style: FilledButton.styleFrom(backgroundColor: Colors.red.shade800),
            onPressed: () => Navigator.of(dialogContext).pop(true),
            icon: const Icon(Icons.sos),
            label: const Text('Send SOS'),
          ),
        ],
      ),
    );
    final value = confirmed == true ? controller.text.trim() : null;
    controller.dispose();
    return value;
  }

  Future<void> _submitPendingSos() async {
    if (_isBackupDevice || _pendingSos.isEmpty) return;
    final credential = await CompetitionDeviceCredentialStore.read();
    if (credential == null) return;
    final remaining = <PendingSos>[];
    for (final sos in _pendingSos) {
      try {
        await _apiClient.requestSos(
          routeId: widget.route.id,
          credential: credential,
          incidentId: sos.incidentId,
          occurredAt: sos.occurredAt,
          latitude: sos.latitude,
          longitude: sos.longitude,
          message: sos.message,
        );
      } catch (_) {
        remaining.add(sos);
      }
    }
    if (!mounted) return;
    setState(() => _pendingSos = remaining);
    await _sosQueue.save(widget.route.id, _runId, remaining);
  }

  Future<void> _pollSosStatus() async {
    if (_isBackupDevice || !mounted) return;
    final credential = await CompetitionDeviceCredentialStore.read();
    if (credential == null) return;
    try {
      final values = await _apiClient.sosStatus(
        routeId: widget.route.id,
        credential: credential,
      );
      for (final value in values) {
        final id = (value['incidentId'] as num).toInt();
        final status = value['status'] as String?;
        final alreadyConfirmed =
            value['competitorConfirmedAtEpochMillis'] != null;
        if ((status != 'ACKNOWLEDGED' && status != 'RESOLVED') ||
            alreadyConfirmed ||
            _seenSosResponses.contains('$id:$status') ||
            !mounted) {
          continue;
        }
        final resolved = status == 'RESOLVED';
        final message =
            (resolved
                    ? value['resolutionMessage']
                    : value['acknowledgementMessage'])
                as String?;
        await showDialog<void>(
          context: context,
          barrierDismissible: false,
          builder: (dialogContext) => AlertDialog(
            title: Text(resolved ? 'SOS resolved' : 'SOS acknowledged'),
            content: Text(
              message?.isNotEmpty == true
                  ? message!
                  : resolved
                  ? 'The RallyMaster has resolved your SOS request.'
                  : 'The RallyMaster has acknowledged your SOS request.',
            ),
            actions: [
              FilledButton(
                onPressed: () => Navigator.of(dialogContext).pop(),
                child: const Text('Confirm'),
              ),
            ],
          ),
        );
        await _apiClient.confirmSos(
          routeId: widget.route.id,
          incidentId: id,
          credential: credential,
        );
        _seenSosResponses.add('$id:$status');
      }
    } catch (_) {}
  }

  Future<void> _pollRouteAlerts() async {
    if (_isBackupDevice || !mounted) return;
    final credential = await CompetitionDeviceCredentialStore.read();
    if (credential == null) return;
    try {
      final values = await _apiClient.routeAlerts(
        routeId: widget.route.id,
        credential: credential,
      );
      for (final value in values) {
        final id = (value['id'] as num?)?.toInt();
        if (id == null || !mounted) continue;
        final type = value['alertType'] as String? ?? 'INFORMATION';
        final required = value['acknowledgementRequired'] == true;
        final acknowledged = value['acknowledgedAtEpochMillis'] != null;
        final message = value['message'] as String? ?? 'Route alert';
        if (!required) {
          if (_seenInformationAlertIds.add(id)) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(
                content: Text('$type: $message'),
                duration: const Duration(seconds: 8),
              ),
            );
          }
          continue;
        }
        if (acknowledged || !_showingRequiredAlertIds.add(id)) continue;
        await showDialog<void>(
          context: context,
          barrierDismissible: false,
          builder: (dialogContext) => AlertDialog(
            icon: Icon(
              type == 'EMERGENCY' ? Icons.warning_amber_rounded : Icons.warning,
              color: type == 'EMERGENCY' ? Colors.red : Colors.orange,
            ),
            title: Text(
              type == 'EMERGENCY' ? 'Emergency alert' : 'Route warning',
            ),
            content: Text(message),
            actions: [
              FilledButton(
                onPressed: () => Navigator.of(dialogContext).pop(),
                child: const Text('Acknowledge'),
              ),
            ],
          ),
        );
        try {
          await _apiClient.acknowledgeRouteAlert(
            routeId: widget.route.id,
            alertId: id,
            credential: credential,
          );
        } catch (_) {
          _showingRequiredAlertIds.remove(id);
        }
      }
    } catch (_) {
      // Polling will retry during the next normal submission interval.
    }
  }

  Future<void> _reportLiveLocation(Position position) async {
    if (widget.deviceRole != 'PRIMARY' || widget.route.id <= 0) return;
    final now = DateTime.now();
    if (_lastLiveLocationReport != null &&
        now.difference(_lastLiveLocationReport!).inSeconds < 10)
      return;
    _lastLiveLocationReport = now;
    final credential = await CompetitionDeviceCredentialStore.read();
    if (credential == null) return;
    try {
      await _apiClient.reportLiveLocation(
        routeId: widget.route.id,
        credential: credential,
        recordedAt: position.timestamp,
        latitude: position.latitude,
        longitude: position.longitude,
        heading: position.heading,
        speed: position.speed,
        accuracy: position.accuracy,
      );
    } catch (_) {
      // Live view is best effort; it must never interrupt checkpoint scoring.
    }
  }

  void _onDetectionStatus(String status) {
    if (mounted) setState(() => _detectionStatus = status);
  }

  void _onPrecisionDriveOrientationChanged() {
    if (!mounted || !_calibrationRequestedAfterStart || _routeCompleted) return;
    if (_sensorFusion.orientation.value.status ==
        PrecisionDriveOrientationStatus.aligned) {
      setState(() {
        _detectionStatus =
            'PrecisionDrive calibrated. Checkpoint detection active.';
      });
    }
  }

  void _recordCrossing(CheckpointCrossing crossing) {
    if (!mounted) return;
    final crossings = {..._crossings, crossing.checkpointId: crossing};
    final wasFinal = _crossings[crossing.checkpointId]?.isFinal == true;
    setState(() {
      _crossings = crossings;
      final routePackage = _routePackage;
      if (routePackage != null) {
        _scores = _calculateScores(routePackage, crossings, _allowances);
      }
    });
    _scrollCompletedCheckpointsToEnd();
    if (_isFinishCheckpoint(crossing.checkpointId)) {
      _sensorFusion.setEnabled(false);
      setState(() {
        _routeCompleted = true;
        _detectionStatus = 'FINISH registered. Route complete.';
      });
      unawaited(_competitionAlerts.playFinishReached());
      unawaited(_detector?.dispose() ?? Future.value());
    }
    unawaited(_crossingStore.save(widget.route.id, _runId, _crossings.values));
    unawaited(_persistActiveSession());
    if (!wasFinal && crossing.isFinal) {
      unawaited(
        _isBackupDevice
            ? _submitBackupEvidence(crossing)
            : _queueResult(crossing),
      );
    }
    if (!_routeCompleted && _isStartCheckpoint(crossing.checkpointId)) {
      _requestCalibrationAfterStart();
    }
  }

  void _scrollCompletedCheckpointsToEnd() {
    if (!widget.scoringMode) return;
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (!_completedCheckpointController.hasClients) return;
      _completedCheckpointController.animateTo(
        _completedCheckpointController.position.maxScrollExtent,
        duration: const Duration(milliseconds: 250),
        curve: Curves.easeOut,
      );
    });
  }

  Future<void> _queueResult(CheckpointCrossing crossing) async {
    if (_isBackupDevice) return;
    final routePackage = _routePackage;
    final score = _scores[crossing.checkpointId];
    CompetitionCheckpoint? checkpoint;
    for (final value in _checkpoints ?? const <CompetitionCheckpoint>[]) {
      if (value.id == crossing.checkpointId) {
        checkpoint = value;
        break;
      }
    }
    if (routePackage == null ||
        checkpoint == null ||
        !const {
          'TIMED_CONTROL',
          'START',
          'RESTART',
          'FINISH',
        }.contains(checkpoint.type)) {
      return;
    }
    final timedControl = checkpoint.type == 'TIMED_CONTROL';
    if (timedControl &&
        (routePackage.timingPlanVersion == null || score == null)) {
      return;
    }
    final actual = crossing.occurredAt;
    final result = PendingResultSubmission(
      submissionId: '$_runId-${crossing.checkpointId}',
      checkpointId: crossing.checkpointId,
      actualArrival: actual,
      timingPlanVersion: routePackage.timingPlanVersion ?? 0,
      expectedArrival: timedControl ? score!.expectedArrival : actual,
      appliedTaMillis: _currentSegmentTaMillis(),
      varianceMillis: timedControl ? score!.varianceMillis : 0,
      points: timedControl ? score!.points : 0,
      result: !timedControl
          ? 'ON_TIME'
          : score!.varianceMillis > 0
          ? 'LATE'
          : score.varianceMillis < 0
          ? 'EARLY'
          : 'ON_TIME',
    );
    final queue = [
      ..._pendingResults.where(
        (value) => value.checkpointId != result.checkpointId,
      ),
      result,
    ];
    if (mounted) setState(() => _pendingResults = queue);
    await _resultQueue.save(widget.route.id, _runId, queue);
    await _submitPendingResults();
  }

  Future<void> _submitBackupEvidence(CheckpointCrossing crossing) async {
    CompetitionCheckpoint? checkpoint;
    for (final value in _checkpoints ?? const <CompetitionCheckpoint>[]) {
      if (value.id == crossing.checkpointId) {
        checkpoint = value;
        break;
      }
    }
    if (checkpoint?.type != 'TIMED_CONTROL') return;
    final credential = await CompetitionDeviceCredentialStore.read();
    if (credential == null) return;
    try {
      await _apiClient.submitBackupEvidence(
        routeId: widget.route.id,
        credential: credential,
        crossing: crossing,
        appliedTaMillis: _currentSegmentTaMillis(),
        clientPoints: _scores[crossing.checkpointId]?.points,
      );
    } catch (_) {
      // Backup evidence is review-only. It remains locally available for
      // telemetry upload if this opportunistic submission cannot be sent.
    }
  }

  Future<void> _submitPendingResults() async {
    if (_isBackupDevice) return;
    if (_pendingResults.isEmpty || _submittingResults) return;
    _submittingResults = true;
    try {
      final credential = await CompetitionDeviceCredentialStore.read();
      if (credential == null) {
        if (mounted) {
          setState(
            () => _lastSubmissionError =
                'This device is not registered for checkpoint submission.',
          );
        }
        return;
      }
      var updated = List<PendingResultSubmission>.of(_pendingResults);
      for (final result in _pendingResults.where(
        (value) =>
            value.status != 'MATCHED' && value.status != 'REVIEW_REQUIRED',
      )) {
        try {
          final status = await _apiClient.submitResult(
            routeId: widget.route.id,
            credential: credential,
            result: result,
          );
          updated = updated
              .map(
                (value) => value.submissionId == result.submissionId
                    ? value.withStatus(status)
                    : value,
              )
              .toList();
          if (mounted) setState(() => _lastSubmissionError = null);
        } on CompetitionApiException catch (error) {
          updated = updated
              .map(
                (value) => value.submissionId == result.submissionId
                    ? value.withStatus('RETRY_NEEDED')
                    : value,
              )
              .toList();
          if (mounted) {
            setState(
              () => _lastSubmissionError = _submissionErrorMessage(error),
            );
          }
          break;
        } catch (_) {
          updated = updated
              .map(
                (value) => value.submissionId == result.submissionId
                    ? value.withStatus('RETRY_NEEDED')
                    : value,
              )
              .toList();
          if (mounted) {
            setState(
              () => _lastSubmissionError =
                  'Unable to reach the server. The result will be retried.',
            );
          }
          break;
        }
      }
      if (mounted) setState(() => _pendingResults = updated);
      await _resultQueue.save(widget.route.id, _runId, updated);
    } finally {
      _submittingResults = false;
    }
  }

  Future<void> _retryPendingResults() async {
    await _submitPendingResults();
    if (!mounted) return;
    final retryNeeded = _pendingResults
        .where(
          (value) =>
              value.status == 'PENDING' || value.status == 'RETRY_NEEDED',
        )
        .length;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          retryNeeded == 0
              ? 'All completed checkpoints are submitted.'
              : _lastSubmissionError == null
              ? '$retryNeeded checkpoint ${retryNeeded == 1 ? 'is' : 'are'} waiting to submit.'
              : '$retryNeeded checkpoint ${retryNeeded == 1 ? 'is' : 'are'} waiting to submit. $_lastSubmissionError',
        ),
      ),
    );
  }

  String _submissionErrorMessage(CompetitionApiException error) {
    return switch (error.statusCode) {
      400 => 'The server rejected the checkpoint result. Check that the route timing plan is current.',
      401 => 'This device is not registered for the active route.',
      403 => 'Checkpoint submission is not permitted by the server.',
      _ => 'Server error (${error.statusCode}). The result will be retried.',
    };
  }

  Future<void> _recoverDeviceCredential() async {
    try {
      final registration = await _apiClient.recoverCredential(
        routeId: widget.route.id,
        deviceId: await CompetitionDeviceIdentity.getOrCreate(),
      );
      if (registration?.deviceCredential == null) {
        throw StateError('The saved registration was not found.');
      }
      await CompetitionDeviceCredentialStore.save(
        registration!.deviceCredential!,
      );
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Device registration restored.')),
        );
      }
    } on CompetitionApiException catch (error) {
      if (mounted) {
        final message = error.statusCode == 404
            ? 'Credential recovery is not available on this server yet. Deploy the latest RallyMaster Server.'
            : 'Unable to restore device registration (server error ${error.statusCode}).';
        ScaffoldMessenger.of(context)
            .showSnackBar(SnackBar(content: Text(message)));
      }
    } catch (error) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('Unable to restore device registration: $error'),
          ),
        );
      }
    }
  }

  void _playPredictedInterceptSound(int checkpointId) {
    if (!_isFinishCheckpoint(checkpointId)) {
      unawaited(_competitionAlerts.playCheckpointRecorded());
    }
  }

  bool _hasRegisteredStart(
    Iterable<CompetitionCheckpoint> checkpoints,
    Map<int, CheckpointCrossing> crossings,
  ) => checkpoints.any(
    (checkpoint) =>
        checkpoint.type == 'START' && crossings.containsKey(checkpoint.id),
  );

  bool _hasCompletedFinish(
    Iterable<CompetitionCheckpoint> checkpoints,
    Map<int, CheckpointCrossing> crossings,
  ) => checkpoints.any(
    (checkpoint) =>
        checkpoint.type == 'FINISH' && crossings.containsKey(checkpoint.id),
  );

  bool _isStartCheckpoint(int checkpointId) =>
      _checkpoints?.any(
        (checkpoint) =>
            checkpoint.id == checkpointId && checkpoint.type == 'START',
      ) ??
      false;

  bool _isFinishCheckpoint(int checkpointId) =>
      _checkpoints?.any(
        (checkpoint) =>
            checkpoint.id == checkpointId && checkpoint.type == 'FINISH',
      ) ??
      false;

  void _requestCalibrationAfterStart() {
    if (_calibrationRequestedAfterStart || !mounted) return;
    _calibrationRequestedAfterStart = true;
    _sensorFusion.requestCalibration();
    setState(() {
      _detectionStatus = 'START registered. Mount the phone and calibrate PrecisionDrive before continuing.';
    });
  }

  Map<int, CheckpointScore> _calculateScores(
    CompetitionRoutePackage routePackage,
    Map<int, CheckpointCrossing> crossings,
    List<TimeAllowance> allowances,
  ) => _scoringService.calculate(
    routePackage: routePackage,
    carNumber: widget.carNumber,
    crossings: crossings.values,
    allowances: allowances,
  );

  int _currentSegmentStartPosition() =>
      _checkpoints
          ?.where(
            (checkpoint) =>
                checkpoint.type == 'RESTART' &&
                _crossings.containsKey(checkpoint.id),
          )
          .fold<int>(
            0,
            (latest, checkpoint) =>
                checkpoint.routePosition != null &&
                    checkpoint.routePosition! > latest
                ? checkpoint.routePosition!
                : latest,
          ) ??
      0;

  int _currentSegmentTaMillis() {
    final segmentStartPosition = _currentSegmentStartPosition();
    return _allowances
        .where(
          (allowance) =>
              allowance.effectiveAfterRoutePosition >= segmentStartPosition,
        )
        .fold<int>(0, (total, allowance) => total + allowance.millis);
  }

  Future<void> _adjustTimeAllowance(
    Duration duration, {
    required bool add,
  }) async {
    final checkpoints = _checkpoints;
    final routePackage = _routePackage;
    if (checkpoints == null || routePackage == null) return;
    final effectiveAfterPosition = checkpoints
        .where((checkpoint) => _crossings.containsKey(checkpoint.id))
        .fold<int>(
          0,
          (latest, checkpoint) =>
              checkpoint.routePosition != null &&
                  checkpoint.routePosition! > latest
              ? checkpoint.routePosition!
              : latest,
        );
    final segmentStartPosition = _currentSegmentStartPosition();
    final existingTotal = _allowances
        .where(
          (allowance) =>
              allowance.effectiveAfterRoutePosition >= segmentStartPosition,
        )
        .fold<int>(0, (total, allowance) => total + allowance.millis);
    if (!add && existingTotal < duration.inMilliseconds) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('There is no remaining time allowance to remove.'),
        ),
      );
      return;
    }
    final allowances = [
      ..._allowances,
      TimeAllowance(
        // A negative record preserves the audit trail and, because it starts
        // at the current position, changes only future controls.
        millis: add ? duration.inMilliseconds : -duration.inMilliseconds,
        effectiveAfterRoutePosition: effectiveAfterPosition,
      ),
    ];
    setState(() {
      _allowances = allowances;
      _scores = _calculateScores(routePackage, _crossings, allowances);
    });
    await _timeAllowanceStore.save(widget.route.id, _runId, allowances);
    await _persistActiveSession();
  }

  Future<void> _uploadTelemetry() async {
    final capturedCrossings = _crossings.values
        .where((crossing) => crossing.isFinal && crossing.samples.isNotEmpty)
        .toList(growable: false);
    if (capturedCrossings.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('No checkpoint telemetry is available yet.'),
        ),
      );
      return;
    }
    setState(() => _uploadingTelemetry = true);
    try {
      final credential = await CompetitionDeviceCredentialStore.read();
      if (credential == null) throw const _CheckpointDownloadException();
      // Route items may have been deleted and recreated after the device
      // captured a crossing. Refresh only for upload validation so stale local
      // diagnostic evidence is preserved but never submitted as a current
      // checkpoint.
      final currentPackage = await _apiClient.downloadRoutePackage(
        routeId: widget.route.id,
        credential: credential,
      );
      final activeCheckpointIds = currentPackage.checkpoints
          .map((checkpoint) => checkpoint.id)
          .toSet();
      final crossings = capturedCrossings
          .where(
            (crossing) => activeCheckpointIds.contains(crossing.checkpointId),
          )
          .toList(growable: false);
      if (crossings.isEmpty) {
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(
              content: Text(
                'The route has changed since this telemetry was recorded. No current checkpoint telemetry is available to upload.',
              ),
            ),
          );
        }
        return;
      }
      final result = await _apiClient.uploadTelemetry(
        routeId: widget.route.id,
        credential: credential,
        crossings: crossings,
      );
      if (!mounted) return;
      final message = result.accepted == 0
          ? 'Telemetry was already uploaded.'
          : 'Uploaded ${result.accepted} checkpoint telemetry record${result.accepted == 1 ? '' : 's'}.';
      ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text(message)));
    } on CompetitionApiException catch (error) {
      if (!mounted) return;
      final message = error.statusCode == 401
          ? 'This device is not registered for the selected route.'
          : 'Unable to upload telemetry (HTTP ${error.statusCode}). ${_telemetryErrorMessage(error)}';
      ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text(message)));
    } catch (_) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text('Unable to upload telemetry. Please try again.'),
          ),
        );
      }
    } finally {
      if (mounted) setState(() => _uploadingTelemetry = false);
    }
  }

  String _telemetryErrorMessage(CompetitionApiException error) {
    final responseBody = error.responseBody;
    if (responseBody == null || responseBody.isEmpty) {
      return 'Please try again.';
    }
    try {
      final message = jsonDecode(responseBody) as Map<String, dynamic>;
      return message['message'] as String? ?? responseBody;
    } catch (_) {
      return responseBody;
    }
  }

  @override
  Widget build(BuildContext context) => PrecisionDriveCalibrationGate(
    sensorFusion: _sensorFusion,
    child: Scaffold(
      appBar: AppBar(
        title: Text(
          widget.scoringMode ? 'RallyMaster Compete' : 'Downloaded checkpoints',
        ),
        actions: [
          if (!_isBackupDevice)
            IconButton(
              tooltip: 'Request SOS assistance',
              color: Colors.red.shade700,
              onPressed: _requestSos,
              icon: const Icon(Icons.sos),
            ),
          PopupMenuButton<_CheckpointMenuAction>(
            tooltip: 'Menu',
            icon: const Icon(Icons.settings_outlined),
            onSelected: (action) {
              switch (action) {
                case _CheckpointMenuAction.recalibratePrecisionDrive:
                  if (!_routeCompleted) _sensorFusion.requestCalibration();
                case _CheckpointMenuAction.uploadTelemetry:
                  _uploadTelemetry();
                case _CheckpointMenuAction.retryCheckpointSubmissions:
                  _retryPendingResults();
                case _CheckpointMenuAction.addBackupDevice:
                  final entryId = widget.entryId;
                  if (entryId != null) {
                    Navigator.of(context).push<void>(
                      MaterialPageRoute<void>(
                        builder: (_) =>
                            BackupPairingCodeScreen(entryId: entryId),
                      ),
                    );
                  }
                case _CheckpointMenuAction.scoreboard:
                  Navigator.of(context).push<void>(
                    MaterialPageRoute<void>(
                      builder: (_) => ScoreboardScreen(
                        rally: widget.rally,
                        route: widget.route,
                      ),
                    ),
                  );
                case _CheckpointMenuAction.reregisterDevice:
                  _recoverDeviceCredential();
                case _CheckpointMenuAction.about:
                  showDialog<void>(
                    context: context,
                    builder: (_) => const RallyMasterCompeteAboutDialog(),
                  );
              }
            },
            itemBuilder: (_) => [
              if (!_routeCompleted)
                const PopupMenuItem(
                  value: _CheckpointMenuAction.recalibratePrecisionDrive,
                  child: Text('Recalibrate PrecisionDrive'),
                ),
              if (!_isBackupDevice && widget.entryId != null)
                const PopupMenuItem(
                  value: _CheckpointMenuAction.addBackupDevice,
                  child: Text('Add backup device'),
                ),
              if (!_isBackupDevice)
                PopupMenuItem(
                  value: _CheckpointMenuAction.uploadTelemetry,
                  enabled: !_uploadingTelemetry,
                  child: Text(
                    _uploadingTelemetry
                        ? 'Uploading telemetry…'
                        : 'Upload telemetry',
                  ),
                ),
              const PopupMenuItem(
                value: _CheckpointMenuAction.scoreboard,
                child: Text('Live scoreboard'),
              ),
              const PopupMenuItem(
                value: _CheckpointMenuAction.reregisterDevice,
                child: Text('Reregister device'),
              ),
              if (!_isBackupDevice)
                PopupMenuItem(
                  value: _CheckpointMenuAction.retryCheckpointSubmissions,
                  enabled: !_submittingResults && _hasRetryableSubmissions,
                  child: const Text('Retry checkpoint submissions'),
                ),
              const PopupMenuItem(
                value: _CheckpointMenuAction.about,
                child: Text('About'),
              ),
            ],
          ),
        ],
      ),
      body: SafeArea(child: _buildBody()),
    ),
  );

  Widget _buildBody() {
    if (_loading) {
      return const Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            CircularProgressIndicator(),
            SizedBox(height: 16),
            Text('Downloading checkpoints…'),
          ],
        ),
      );
    }
    if (_error != null) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(_error!, textAlign: TextAlign.center),
              const SizedBox(height: 16),
              FilledButton.icon(
                onPressed: _download,
                icon: const Icon(Icons.refresh),
                label: const Text('Try again'),
              ),
            ],
          ),
        ),
      );
    }
    final checkpoints = _checkpoints!;
    if (widget.scoringMode) return _buildScoringBody(checkpoints);
    return LayoutBuilder(
      builder: (context, constraints) {
        final header = <Widget>[
          _GpsAccuracyStatusBar(accuracyMeters: _gpsAccuracyMeters),
          Container(
            color: Theme.of(context).colorScheme.tertiaryContainer,
            padding: const EdgeInsets.all(12),
            child: const Text(
              'TESTING ONLY — downloaded checkpoint plan',
              textAlign: TextAlign.center,
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
            child: Text(
              '${widget.rally.name} — ${widget.route.name}',
              style: Theme.of(context).textTheme.titleMedium
                  ?.copyWith(fontWeight: FontWeight.w700),
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 8, 16, 0),
            child: Row(
              children: [
                const Text('Rally Time'),
                const Spacer(),
                Text(
                  _rallyTime,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
              ],
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 4, 16, 0),
            child: Row(
              children: [
                const Text('Car Number'),
                const Spacer(),
                Text(
                  widget.carNumber.toString(),
                  style: Theme.of(context).textTheme.titleMedium,
                ),
              ],
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 4, 16, 0),
            child: Row(
              children: [
                const Text('Segment TA'),
                const Spacer(),
                Text(
                  _formatDuration(_currentSegmentTaMillis()),
                  style: Theme.of(context).textTheme.titleMedium,
                ),
              ],
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 4, 16, 0),
            child: Row(
              children: [
                const Text('Score'),
                const Spacer(),
                Text(
                  _scores.values
                      .fold<int>(0, (total, score) => total + score.points)
                      .toString(),
                  style: Theme.of(context).textTheme.titleMedium,
                ),
              ],
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 8, 16, 0),
            child: Row(
              children: [
                Text('TA', style: Theme.of(context).textTheme.titleMedium),
                const Spacer(),
                _TaStepControl(
                  label: '30 sec',
                  onAdd: () => _adjustTimeAllowance(
                    const Duration(seconds: 30),
                    add: true,
                  ),
                  onRemove: () => _adjustTimeAllowance(
                    const Duration(seconds: 30),
                    add: false,
                  ),
                ),
                const SizedBox(width: 8),
                _TaStepControl(
                  label: '1 min',
                  onAdd: () => _adjustTimeAllowance(
                    const Duration(minutes: 1),
                    add: true,
                  ),
                  onRemove: () => _adjustTimeAllowance(
                    const Duration(minutes: 1),
                    add: false,
                  ),
                ),
              ],
            ),
          ),
          if (_detectionStatus != null)
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16),
              child: Text(
                _detectionStatus!,
                textAlign: TextAlign.center,
                style: Theme.of(context).textTheme.bodySmall,
              ),
            ),
          const SizedBox(height: 8),
        ];
        final checkpointTable = _checkpointTable(checkpoints);
        final landscape = constraints.maxWidth > constraints.maxHeight;
        if (landscape) {
          return SingleChildScrollView(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                ...header,
                SizedBox(
                  height: math.max(260, constraints.maxHeight * 0.70),
                  child: checkpointTable,
                ),
              ],
            ),
          );
        }
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            ...header,
            Expanded(child: checkpointTable),
          ],
        );
      },
    );
  }

  Widget _buildScoringBody(List<CompetitionCheckpoint> checkpoints) {
    final completed =
        checkpoints
            .where((checkpoint) => _crossings[checkpoint.id]?.isFinal == true)
            .toList(growable: false)
          ..sort(
            (left, right) =>
                (left.routePosition ?? 0).compareTo(right.routePosition ?? 0),
          );
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        _GpsAccuracyStatusBar(accuracyMeters: _gpsAccuracyMeters),
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 14, 16, 8),
          child: Text(
            '${widget.rally.name} — ${widget.route.name}',
            textAlign: TextAlign.center,
            style: Theme.of(context).textTheme.titleMedium
                ?.copyWith(fontWeight: FontWeight.w700),
          ),
        ),
        if (_isBackupDevice)
          Container(
            color: Theme.of(context).colorScheme.tertiaryContainer,
            padding: const EdgeInsets.symmetric(vertical: 6, horizontal: 12),
            child: const Text(
              'BACKUP DEVICE — scoring is retained locally and is not submitted.',
              textAlign: TextAlign.center,
            ),
          ),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: _scoringSummaryGrid(),
        ),
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
          child: _timeAllowanceControls(),
        ),
        if (_detectionStatus != null)
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 0, 16, 8),
            child: Text(
              _detectionStatus!,
              textAlign: TextAlign.center,
              style: Theme.of(context).textTheme.bodySmall,
            ),
          ),
        const Divider(height: 1),
        Expanded(child: _completedCheckpointTable(completed)),
      ],
    );
  }

  Widget _scoringSummaryGrid() {
    final totalScore = _scores.values.fold<int>(
      0,
      (total, score) => total + score.points,
    );
    final cells = [
      _ScoreSummaryCell(label: 'Rally Time', value: _rallyTime),
      _ScoreSummaryCell(
        label: 'Car Number',
        value: widget.carNumber.toString(),
      ),
      _ScoreSummaryCell(label: 'Segment Start', value: _segmentStartTime),
      _ScoreSummaryCell(
        label: 'Segment TA',
        value: _formatDuration(_currentSegmentTaMillis()),
      ),
      _ScoreSummaryCell(label: 'Score', value: totalScore.toString()),
      if (_routePackage?.rallySpeed != null)
        _ScoreSummaryCell(
          label: 'Rally Speed',
          value: _formatRallySpeed(_routePackage!),
        ),
    ];
    return LayoutBuilder(
      builder: (context, constraints) {
        final columns = constraints.maxWidth >= 650 ? 5 : 2;
        final itemWidth = (constraints.maxWidth - (columns - 1) * 8) / columns;
        return Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            for (final cell in cells) SizedBox(width: itemWidth, child: cell),
          ],
        );
      },
    );
  }

  String _formatRallySpeed(CompetitionRoutePackage routePackage) {
    final speed = routePackage.rallySpeed!;
    final unit = routePackage.distanceUnit == 'KILOMETERS' ? 'km/h' : 'mph';
    final formatted = speed == speed.roundToDouble()
        ? speed.toStringAsFixed(0)
        : speed.toStringAsFixed(1);
    return '$formatted $unit';
  }

  String get _segmentStartTime {
    final routePackage = _routePackage;
    if (routePackage == null) return '—';
    final latestRestart = (_checkpoints ?? const <CompetitionCheckpoint>[])
        .where(
          (checkpoint) =>
              checkpoint.type == 'RESTART' &&
              _crossings.containsKey(checkpoint.id),
        )
        .fold<CompetitionCheckpoint?>(
          null,
          (latest, checkpoint) =>
              latest == null ||
                  (checkpoint.routePosition ?? 0) > (latest.routePosition ?? 0)
              ? checkpoint
              : latest,
        );
    final carOffset =
        widget.carNumber *
        (routePackage.carStartIntervalMillis ??
            const Duration(minutes: 1).inMilliseconds);
    final carZeroMillis = latestRestart == null
        ? routePackage.carZeroStartEpochMillis
        : latestRestart.carZeroIdealArrivalEpochMillis == null
        ? null
        : _roundUpToMinute(
            latestRestart.carZeroIdealArrivalEpochMillis! +
                (routePackage.restartIntervalMillis ?? 0) +
                carOffset,
          );
    if (carZeroMillis == null) return '—';
    return _formatTime(
      DateTime.fromMillisecondsSinceEpoch(
        latestRestart == null ? carZeroMillis + carOffset : carZeroMillis,
      ).toLocal(),
    );
  }

  int _roundUpToMinute(int epochMillis) =>
      ((epochMillis + Duration.millisecondsPerMinute - 1) ~/
          Duration.millisecondsPerMinute) *
      Duration.millisecondsPerMinute;

  Widget _timeAllowanceControls() => Row(
    children: [
      Text('TA', style: Theme.of(context).textTheme.titleMedium),
      const Spacer(),
      _TaStepControl(
        label: '30 sec',
        onAdd: () =>
            _adjustTimeAllowance(const Duration(seconds: 30), add: true),
        onRemove: () =>
            _adjustTimeAllowance(const Duration(seconds: 30), add: false),
      ),
      const SizedBox(width: 8),
      _TaStepControl(
        label: '1 min',
        onAdd: () =>
            _adjustTimeAllowance(const Duration(minutes: 1), add: true),
        onRemove: () =>
            _adjustTimeAllowance(const Duration(minutes: 1), add: false),
      ),
    ],
  );

  Widget _completedCheckpointTable(List<CompetitionCheckpoint> checkpoints) {
    if (checkpoints.isEmpty) {
      return const Center(
        child: Text('Completed checkpoints will appear here.'),
      );
    }
    return Scrollbar(
      controller: _completedCheckpointController,
      child: SingleChildScrollView(
        controller: _completedCheckpointController,
        padding: const EdgeInsets.all(12),
        child: SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: DataTable(
            columns: const [
              DataColumn(label: Text('Checkpoint')),
              DataColumn(label: Text('Type')),
              DataColumn(label: Text('Score')),
              DataColumn(label: Text('Time')),
              DataColumn(label: Text('Status')),
            ],
            rows: checkpoints
                .map(
                  (checkpoint) => DataRow(
                    cells: [
                      DataCell(
                        Text(
                          checkpoint.number == null
                              ? '—'
                              : 'CP ${checkpoint.number}',
                        ),
                      ),
                      DataCell(Text(_formatType(checkpoint.type))),
                      DataCell(Text(_formatScore(_scores[checkpoint.id]))),
                      DataCell(
                        Text(
                          _formatFinalTrajectoryTime(_crossings[checkpoint.id]),
                        ),
                      ),
                      DataCell(_completedStatusCell(checkpoint)),
                    ],
                  ),
                )
                .toList(growable: false),
          ),
        ),
      ),
    );
  }

  Widget _completedStatusCell(CompetitionCheckpoint checkpoint) {
    return _submissionStatusCell(checkpoint.id, recorded: true);
  }

  Widget _checkpointTable(List<CompetitionCheckpoint> checkpoints) =>
      checkpoints.isEmpty
      ? const Center(child: Text('No checkpoints were downloaded.'))
      : SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          scrollDirection: Axis.horizontal,
          child: SingleChildScrollView(
            child: DataTable(
              columns: const [
                DataColumn(label: Text('Checkpoint')),
                DataColumn(label: Text('Type')),
                DataColumn(label: Text('Name')),
                DataColumn(label: Text('Distance')),
                DataColumn(label: Text('Latitude')),
                DataColumn(label: Text('Longitude')),
                DataColumn(label: Text('Crossed')),
                DataColumn(label: Text('Baseline')),
                DataColumn(label: Text('Provisional')),
                DataColumn(label: Text('Final trajectory')),
                DataColumn(label: Text('Expected')),
                DataColumn(label: Text('Score')),
                DataColumn(label: Text('Status')),
              ],
              rows: checkpoints.map(_row).toList(growable: false),
            ),
          ),
        );

  DataRow _row(CompetitionCheckpoint checkpoint) => DataRow(
    color: _crossings.containsKey(checkpoint.id)
        ? WidgetStatePropertyAll(
            Theme.of(context).colorScheme.secondaryContainer,
          )
        : null,
    cells: [
      DataCell(
        Text(checkpoint.number == null ? '—' : 'CP ${checkpoint.number}'),
      ),
      DataCell(Text(_formatType(checkpoint.type))),
      DataCell(
        Text(checkpoint.name?.isNotEmpty == true ? checkpoint.name! : '—'),
      ),
      DataCell(
        Text(
          checkpoint.distance == null
              ? '—'
              : '${checkpoint.distance!.toStringAsFixed(3)} mi',
        ),
      ),
      DataCell(Text(checkpoint.latitude?.toStringAsFixed(6) ?? '—')),
      DataCell(Text(checkpoint.longitude?.toStringAsFixed(6) ?? '—')),
      DataCell(
        Icon(
          _crossings.containsKey(checkpoint.id)
              ? Icons.check_circle
              : Icons.radio_button_unchecked,
          color: _crossings.containsKey(checkpoint.id)
              ? Theme.of(context).colorScheme.primary
              : null,
        ),
      ),
      DataCell(Text(_formatBaselineTime(_crossings[checkpoint.id]))),
      DataCell(Text(_formatTrajectoryTime(_crossings[checkpoint.id]))),
      DataCell(Text(_formatFinalTrajectoryTime(_crossings[checkpoint.id]))),
      DataCell(Text(_formatExpectedTime(_scores[checkpoint.id]))),
      DataCell(Text(_formatScore(_scores[checkpoint.id]))),
      DataCell(
        _submissionStatusCell(
          checkpoint.id,
          recorded: _crossings.containsKey(checkpoint.id),
        ),
      ),
    ],
  );

  String _formatDuration(int millis) {
    final seconds = millis.abs() ~/ 1000;
    final sign = millis < 0 ? '-' : '';
    return '$sign${seconds ~/ 60}:${(seconds % 60).toString().padLeft(2, '0')}';
  }

  String _formatRallyTime() {
    final routePackage = _routePackage;
    final now = DateTime.now();
    if (routePackage?.scoringUnit == 'CENTS') {
      final cents =
          (now.second * Duration.millisecondsPerSecond + now.millisecond) ~/
          600;
      return '${now.hour.toString().padLeft(2, '0')}:'
          '${now.minute.toString().padLeft(2, '0')}.'
          '${cents.toString().padLeft(2, '0')}';
    }
    return '${now.hour.toString().padLeft(2, '0')}:'
        '${now.minute.toString().padLeft(2, '0')}:'
        '${now.second.toString().padLeft(2, '0')}';
  }

  String _formatExpectedTime(CheckpointScore? score) {
    if (score == null) return '—';
    return _formatTimeWithMillis(score.expectedArrival);
  }

  String _formatScore(CheckpointScore? score) {
    if (score == null) return '—';
    final timing = switch (score.varianceMillis) {
      > 0 => 'Late',
      < 0 => 'Early',
      _ => 'On Time',
    };
    return '${score.points} $timing';
  }

  bool get _hasRetryableSubmissions => _pendingResults.any(
    (value) => value.status == 'PENDING' || value.status == 'RETRY_NEEDED',
  );

  Widget _submissionStatusCell(int checkpointId, {bool recorded = false}) {
    if (_isBackupDevice) {
      return Text(
        recorded ? 'LOCAL ONLY' : '—',
        style: TextStyle(
          color: recorded ? Colors.blueGrey : null,
          fontWeight: recorded ? FontWeight.w600 : null,
        ),
      );
    }
    PendingResultSubmission? value;
    for (final item in _pendingResults) {
      if (item.checkpointId == checkpointId) {
        value = item;
        break;
      }
    }
    if (value == null) {
      return Text(
        recorded ? 'PENDING' : '—',
        style: TextStyle(
          color: recorded ? Colors.orange : null,
          fontWeight: recorded ? FontWeight.w600 : null,
        ),
      );
    }
    final color = switch (value.status) {
      'MATCHED' => Colors.green,
      'REVIEW_REQUIRED' => Colors.orange,
      'RETRY_NEEDED' => Colors.red,
      _ => Colors.blue,
    };
    final label = switch (value.status) {
      'MATCHED' => 'SUBMITTED / MATCHED',
      'REVIEW_REQUIRED' => 'SUBMITTED / REVIEW',
      'RETRY_NEEDED' => 'RETRY NEEDED',
      _ => 'PENDING',
    };
    return Text(
      label,
      style: TextStyle(color: color, fontWeight: FontWeight.w600),
    );
  }

  String _formatType(String type) => type
      .split('_')
      .map((word) => '${word[0]}${word.substring(1).toLowerCase()}')
      .join(' ');

  String _formatCrossingTime(CheckpointCrossing? crossing) {
    if (crossing == null) return '—';
    return _formatTimeWithMillis(crossing.occurredAt);
  }

  String _formatBaselineTime(CheckpointCrossing? crossing) =>
      crossing == null || !crossing.isFinal
      ? 'Pending'
      : _formatCrossingTime(crossing);

  String _formatTrajectoryTime(CheckpointCrossing? crossing) {
    final time = crossing?.trajectoryOccurredAt;
    if (time == null) return '—';
    return _formatTimeWithMillis(time);
  }

  String _formatFinalTrajectoryTime(CheckpointCrossing? crossing) {
    final time = crossing?.finalTrajectoryOccurredAt;
    if (time == null) return '—';
    return _formatTimeWithMillis(time);
  }

  String _formatTimeWithMillis(DateTime time) {
    final seconds = _formatTime(time);
    final millisecond = time.millisecond.toString().padLeft(3, '0');
    return '$seconds.$millisecond';
  }

  String _formatTime(DateTime time) {
    final hour = time.hour.toString().padLeft(2, '0');
    final minute = time.minute.toString().padLeft(2, '0');
    final second = time.second.toString().padLeft(2, '0');
    return '$hour:$minute:$second';
  }
}

class _ScoreSummaryCell extends StatelessWidget {
  const _ScoreSummaryCell({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) => DecoratedBox(
    decoration: BoxDecoration(
      color: Theme.of(context).colorScheme.surfaceContainerHighest,
      borderRadius: BorderRadius.circular(8),
    ),
    child: Padding(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 8),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        mainAxisSize: MainAxisSize.min,
        children: [
          Text(label, style: Theme.of(context).textTheme.labelSmall),
          const SizedBox(height: 2),
          Text(
            value,
            overflow: TextOverflow.ellipsis,
            style: Theme.of(context).textTheme.titleSmall
                ?.copyWith(fontWeight: FontWeight.w700),
          ),
        ],
      ),
    ),
  );
}

class _CheckpointDownloadException implements Exception {
  const _CheckpointDownloadException();
}

class _GpsAccuracyStatusBar extends StatelessWidget {
  const _GpsAccuracyStatusBar({required this.accuracyMeters});

  final double? accuracyMeters;

  @override
  Widget build(BuildContext context) {
    final accuracy = accuracyMeters;
    final color = accuracy == null
        ? Theme.of(context).colorScheme.outline
        : accuracy <= 10
        ? Colors.green
        : accuracy <= 30
        ? Colors.orange
        : Colors.red;
    final label = accuracy == null
        ? 'GPS —'
        : 'GPS ± ${accuracy.toStringAsFixed(1)} m';
    return Container(
      width: double.infinity,
      color: Theme.of(context).colorScheme.surfaceContainerHighest,
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(Icons.satellite_alt_outlined, color: color, size: 20),
          const SizedBox(width: 8),
          Text(
            label,
            style: TextStyle(color: color, fontWeight: FontWeight.w700),
          ),
        ],
      ),
    );
  }
}

class _TaStepControl extends StatelessWidget {
  const _TaStepControl({
    required this.label,
    required this.onAdd,
    required this.onRemove,
  });

  final String label;
  final VoidCallback onAdd;
  final VoidCallback onRemove;

  @override
  Widget build(BuildContext context) => Row(
    mainAxisSize: MainAxisSize.min,
    crossAxisAlignment: CrossAxisAlignment.center,
    children: [
      Text(label, style: Theme.of(context).textTheme.labelLarge),
      const SizedBox(width: 4),
      Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          SizedBox(
            width: 64,
            height: 46,
            child: FilledButton(
              onPressed: onAdd,
              style: FilledButton.styleFrom(
                padding: EdgeInsets.zero,
                shape: const StadiumBorder(),
              ),
              child: const Center(
                child: Padding(
                  padding: EdgeInsets.only(bottom: 3),
                  child: Text('+', style: TextStyle(fontSize: 30, height: 1)),
                ),
              ),
            ),
          ),
          const SizedBox(height: 4),
          SizedBox(
            width: 64,
            height: 46,
            child: OutlinedButton(
              onPressed: onRemove,
              style: OutlinedButton.styleFrom(
                padding: EdgeInsets.zero,
                shape: const StadiumBorder(),
              ),
              child: const Center(
                child: Padding(
                  padding: EdgeInsets.only(bottom: 3),
                  child: Text('−', style: TextStyle(fontSize: 30, height: 1)),
                ),
              ),
            ),
          ),
        ],
      ),
    ],
  );
}

enum _CheckpointMenuAction {
  recalibratePrecisionDrive,
  uploadTelemetry,
  retryCheckpointSubmissions,
  reregisterDevice,
  addBackupDevice,
  scoreboard,
  about,
}
