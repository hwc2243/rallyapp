import 'dart:async';
import 'dart:math' as math;

import 'package:geolocator/geolocator.dart';
import 'package:rally_lib/rally_lib.dart';

import '../models/checkpoint_crossing.dart';
import '../models/competition_checkpoint.dart';

/// Foreground-only checkpoint recognition used while scoring is under
/// development. It records a local crossing, but deliberately has no scoring
/// or result-submission behavior.
class CheckpointDetectionService {
  CheckpointDetectionService({
    required List<CompetitionCheckpoint> checkpoints,
    required this.onCrossing,
    this.onPredictedInterceptPassed,
    required Iterable<CheckpointCrossing> existingCrossings,
    required this.acquisitionRadiusMeters,
    this.sensorFusion,
    this.onGpsPosition,
    this.onDetectionStatus,
  }) : _checkpoints = checkpoints
           .where(
             (checkpoint) =>
                 checkpoint.latitude != null && checkpoint.longitude != null,
           )
           .toList(growable: false),
       _crossedCheckpointIds = {
         for (final crossing in existingCrossings) crossing.checkpointId,
       };

  static const finalInterceptToleranceMeters = 40.0;
  static const headingHalfConeDegrees = 60.0;
  static const startConfirmationSamples = 3;

  final List<CompetitionCheckpoint> _checkpoints;
  final void Function(CheckpointCrossing crossing) onCrossing;

  /// Fast audible-feedback hook. This fires once the vehicle has passed a
  /// predicted directional-control intercept, before its final result is emitted.
  final void Function(int checkpointId)? onPredictedInterceptPassed;
  final Set<int> _crossedCheckpointIds;
  final SensorFusionService? sensorFusion;
  final void Function(Position position)? onGpsPosition;

  /// Human-readable acquisition progress, currently used for START/FINISH
  /// proximity diagnostics.
  final void Function(String status)? onDetectionStatus;
  final double acquisitionRadiusMeters;
  final Map<int, _CheckpointCandidate> _candidates = {};
  StreamSubscription<Position>? _subscription;
  var _finished = false;

  Future<void> start() async {
    await _ensureLocationAccess();
    _subscription = Geolocator.getPositionStream(
      locationSettings: const LocationSettings(
        accuracy: LocationAccuracy.high,
        // START and FINISH can be confirmed while the competitor is standing
        // still. A one-metre filter can suppress the third otherwise-valid
        // external-GPS reading indefinitely, leaving START at "2 of 3".
        // Accept every provider update and let the checkpoint rules decide
        // whether each fix is accurate enough to use.
        distanceFilter: 0,
      ),
    ).listen(_onPosition);
  }

  Future<void> dispose() => _subscription?.cancel() ?? Future.value();

  void _onPosition(Position position) {
    if (_finished) return;
    onGpsPosition?.call(position);
    sensorFusion?.updateGps(position);
    // Some platform location providers expose a whole-second GPS timestamp.
    // Score timing is based on the phone clock, so retain the instant this
    // location event reached the competing device, including milliseconds.
    final processedPosition = _precisionDrivePosition(position, DateTime.now());
    for (final checkpoint in _checkpoints) {
      if (_finished) return;
      final candidate = _candidates[checkpoint.id];
      // A scored directional control remains active solely for telemetry
      // collection until the car exits its radius. It cannot score or sound a
      // second time, but its eventual update contains the complete in-radius
      // path for review and upload.
      if (candidate?.finalCrossing != null) {
        if (distanceTo(checkpoint, processedPosition) <=
            acquisitionRadiusMeters) {
          candidate!.record(
            processedPosition,
            distanceTo(checkpoint, processedPosition),
          );
        } else {
          _candidates.remove(checkpoint.id);
          onCrossing(candidate!.finalCrossing!.withSamples(candidate.samples));
        }
        continue;
      }
      if (_crossedCheckpointIds.contains(checkpoint.id)) continue;
      // A route may use the same physical location for START and FINISH.
      // Do not allow registration at START to complete the route; FINISH is
      // eligible only after another checkpoint has been recorded.
      if (checkpoint.type == 'FINISH' && !_hasRegisteredRouteCheckpoint()) {
        continue;
      }
      final distance = distanceTo(checkpoint, processedPosition);
      if (_isProximityCheckpoint(checkpoint)) {
        _considerProximityConfirmation(
          checkpoint,
          processedPosition,
          distance,
          candidate,
        );
        continue;
      }
      if (distance <= acquisitionRadiusMeters) {
        final activeCandidate = candidate ?? _CheckpointCandidate();
        _candidates[checkpoint.id] = activeCandidate;
        activeCandidate.record(processedPosition, distance);
        if (_headingMatches(checkpoint, processedPosition.heading)) {
          activeCandidate.consider(processedPosition, distance);
          final trajectory = _trajectoryIntercept(checkpoint, activeCandidate);
          if (trajectory != null && !activeCandidate.provisionalReported) {
            activeCandidate.provisionalReported = true;
            activeCandidate.provisionalTrajectory = trajectory;
          }
          final predicted = activeCandidate.provisionalTrajectory;
          if (predicted != null &&
              _isValidPostInterceptConfirmation(
                checkpoint,
                predicted,
                processedPosition,
              )) {
            final finalTrajectory = _interceptBetween(
              checkpoint,
              predicted.firstPosition,
              processedPosition,
            );
            if (finalTrajectory != null) {
              // The car has passed the predicted intercept. Sound feedback is
              // immediate, while the following final emission posts the score.
              onPredictedInterceptPassed?.call(checkpoint.id);
              _completeIfValid(
                checkpoint,
                activeCandidate,
                trajectory: predicted,
                finalTrajectory: finalTrajectory,
                retainTelemetryUntilRadiusExit: true,
              );
            }
          }
        }
      } else if (candidate != null) {
        _candidates.remove(checkpoint.id);
        // Keep every point while the vehicle is inside the acquisition
        // radius. The first point outside is retained only for the final
        // intercept calculation; it is deliberately not stored as telemetry.
        // This provides fast provisional feedback while retaining the whole
        // in-radius path through the checkpoint for later review.
        _completeIfValid(
          checkpoint,
          candidate,
          postCheckpointPosition: processedPosition,
        );
      }
    }
  }

  /// START and FINISH are proximity confirmations, not directional crossings.
  /// A competitor may be walking at either point and does not need to enter
  /// and exit the acquisition radius or establish a vehicle heading.
  void _considerProximityConfirmation(
    CompetitionCheckpoint checkpoint,
    Position position,
    double distance,
    _CheckpointCandidate? candidate,
  ) {
    final label = checkpoint.type;
    if (distance > acquisitionRadiusMeters) {
      onDetectionStatus?.call(
        '$label: ${distance.toStringAsFixed(1)} m away — enter the '
        '${acquisitionRadiusMeters.toStringAsFixed(0)} m acquisition radius.',
      );
      return;
    }
    final activeCandidate = candidate ?? _CheckpointCandidate();
    _candidates[checkpoint.id] = activeCandidate;
    activeCandidate.record(position, distance);
    final acceptanceRadius = (position.accuracy * 1.25)
        .clamp(15.0, 40.0)
        .toDouble();
    if (!position.accuracy.isFinite || position.accuracy > 40.0) {
      onDetectionStatus?.call(
        '$label: GPS accuracy is ${position.accuracy.toStringAsFixed(1)} m — '
        'need 40 m or better.',
      );
      return;
    }
    if (distance > acceptanceRadius) {
      onDetectionStatus?.call(
        '$label: ${distance.toStringAsFixed(1)} m from the checkpoint — '
        'move within ${acceptanceRadius.toStringAsFixed(1)} m '
        '(GPS ±${position.accuracy.toStringAsFixed(1)} m).',
      );
      return;
    }
    if (position.accuracy.isFinite &&
        position.accuracy <= 40.0 &&
        distance <= acceptanceRadius) {
      activeCandidate.consider(position, distance);
      activeCandidate.validProximitySamples++;
    }
    onDetectionStatus?.call(
      '$label: ${activeCandidate.validProximitySamples} of '
      '$startConfirmationSamples accurate readings confirmed.',
    );
    if (activeCandidate.validProximitySamples >= startConfirmationSamples) {
      _candidates.remove(checkpoint.id);
      _completeIfValid(checkpoint, activeCandidate);
    }
  }

  /// Replaces a degraded GPS sample with the bounded sensor prediction only
  /// after PrecisionDrive has completed calibration and elected to assist.
  Position _precisionDrivePosition(Position gpsPosition, DateTime capturedAt) {
    final activeSensorFusion = sensorFusion;
    final estimate =
        activeSensorFusion != null && activeSensorFusion.isAssisting
        ? activeSensorFusion.locationEstimate
        : null;
    return Position(
      latitude: estimate?.latitude ?? gpsPosition.latitude,
      longitude: estimate?.longitude ?? gpsPosition.longitude,
      timestamp: capturedAt,
      accuracy: estimate?.accuracy ?? gpsPosition.accuracy,
      altitude: gpsPosition.altitude,
      altitudeAccuracy: gpsPosition.altitudeAccuracy,
      heading: estimate?.heading ?? gpsPosition.heading,
      headingAccuracy: gpsPosition.headingAccuracy,
      speed: estimate?.speed ?? gpsPosition.speed,
      speedAccuracy: gpsPosition.speedAccuracy,
      floor: gpsPosition.floor,
      isMocked: gpsPosition.isMocked,
      verticalSpeed: gpsPosition.verticalSpeed,
      verticalSpeedAccuracy: gpsPosition.verticalSpeedAccuracy,
    );
  }

  void _completeIfValid(
    CompetitionCheckpoint checkpoint,
    _CheckpointCandidate candidate, {
    Position? postCheckpointPosition,
    _TrajectoryIntercept? trajectory,
    _TrajectoryIntercept? finalTrajectory,
    bool retainTelemetryUntilRadiusExit = false,
  }) {
    final best = candidate.best;
    if (best == null || best.distanceMeters > finalInterceptToleranceMeters) {
      return;
    }
    _crossedCheckpointIds.add(checkpoint.id);
    final crossing = _emitCrossing(
      checkpoint,
      candidate,
      trajectory: trajectory ?? _trajectoryIntercept(checkpoint, candidate),
      finalTrajectory:
          finalTrajectory ??
          (postCheckpointPosition == null
              ? null
              : _postCheckpointTrajectory(
                  checkpoint,
                  candidate,
                  postCheckpointPosition,
                )),
      isFinal: true,
    );
    if (retainTelemetryUntilRadiusExit) {
      candidate.finalCrossing = crossing;
    }
    if (checkpoint.type == 'FINISH') {
      // FINISH is terminal: do not retain a location stream or calculate any
      // further controls after it has been confirmed.
      _finished = true;
      unawaited(dispose());
    }
  }

  static bool _isProximityCheckpoint(CompetitionCheckpoint checkpoint) =>
      checkpoint.type == 'START' || checkpoint.type == 'FINISH';

  bool _hasRegisteredRouteCheckpoint() => _checkpoints.any(
    (checkpoint) =>
        checkpoint.type != 'START' &&
        checkpoint.type != 'FINISH' &&
        _crossedCheckpointIds.contains(checkpoint.id),
  );

  CheckpointCrossing _emitCrossing(
    CompetitionCheckpoint checkpoint,
    _CheckpointCandidate candidate, {
    required bool isFinal,
    _TrajectoryIntercept? trajectory,
    _TrajectoryIntercept? finalTrajectory,
  }) {
    final best = candidate.best!;
    // A directional control uses the final, bracketing trajectory intercept
    // as its authoritative time and position. START/FINISH retain their
    // confirmed closest GPS point because they are proximity controls.
    final authoritativeIntercept = isFinal
        ? finalTrajectory ?? trajectory
        : trajectory;
    final occurredAt =
        authoritativeIntercept?.occurredAt ?? best.position.timestamp.toLocal();
    final crossing = CheckpointCrossing(
      checkpointId: checkpoint.id,
      occurredAt: occurredAt,
      closestDistanceMeters: best.distanceMeters,
      accuracyMeters: best.position.accuracy,
      heading: best.position.heading,
      speed: best.position.speed,
      interceptLatitude:
          authoritativeIntercept?.latitude ?? best.position.latitude,
      interceptLongitude:
          authoritativeIntercept?.longitude ?? best.position.longitude,
      samples: List.unmodifiable(candidate.samples),
      trajectoryOccurredAt: trajectory?.occurredAt,
      trajectoryLatitude: trajectory?.latitude,
      trajectoryLongitude: trajectory?.longitude,
      trajectoryClosestDistanceMeters: trajectory?.distanceMeters,
      finalTrajectoryOccurredAt: finalTrajectory?.occurredAt,
      finalTrajectoryLatitude: finalTrajectory?.latitude,
      finalTrajectoryLongitude: finalTrajectory?.longitude,
      finalTrajectoryClosestDistanceMeters: finalTrajectory?.distanceMeters,
      isFinal: isFinal,
    );
    onCrossing(crossing);
    return crossing;
  }

  static double distanceTo(
    CompetitionCheckpoint checkpoint,
    Position position,
  ) => Geolocator.distanceBetween(
    position.latitude,
    position.longitude,
    checkpoint.latitude!,
    checkpoint.longitude!,
  );

  _TrajectoryIntercept? _trajectoryIntercept(
    CompetitionCheckpoint checkpoint,
    _CheckpointCandidate candidate,
  ) {
    final points = candidate.headingValidSamples;
    if (points.length < 3) return null;
    final latitude = checkpoint.latitude!;
    final metersPerLatitude = 111132.0;
    final metersPerLongitude = 111320.0 * math.cos(latitude * math.pi / 180.0);
    _TrajectoryIntercept? result;
    for (var index = 1; index < points.length; index++) {
      final first = points[index - 1];
      final second = points[index];
      final x1 = (first.longitude - checkpoint.longitude!) * metersPerLongitude;
      final y1 = (first.latitude - latitude) * metersPerLatitude;
      final x2 =
          (second.longitude - checkpoint.longitude!) * metersPerLongitude;
      final y2 = (second.latitude - latitude) * metersPerLatitude;
      final dx = x2 - x1, dy = y2 - y1;
      final lengthSquared = dx * dx + dy * dy;
      if (lengthSquared < 1.0) continue;
      final fraction = (-(x1 * dx + y1 * dy) / lengthSquared).clamp(0.0, 1.0);
      final x = x1 + dx * fraction, y = y1 + dy * fraction;
      final distance = math.sqrt(x * x + y * y);
      if (distance > finalInterceptToleranceMeters && result == null) continue;
      if (result == null || distance < result.distanceMeters) {
        final elapsed = second.timestamp
            .difference(first.timestamp)
            .inMilliseconds;
        result = _TrajectoryIntercept(
          firstPosition: first,
          secondPosition: second,
          occurredAt: first.timestamp
              .add(Duration(milliseconds: (elapsed * fraction).round()))
              .toLocal(),
          latitude: latitude + y / metersPerLatitude,
          longitude: checkpoint.longitude! + x / metersPerLongitude,
          distanceMeters: distance,
          fraction: fraction,
        );
      }
    }
    return result;
  }

  static bool _isValidPostInterceptConfirmation(
    CompetitionCheckpoint checkpoint,
    _TrajectoryIntercept predicted,
    Position position,
  ) {
    if (!position.accuracy.isFinite ||
        position.accuracy > 40 ||
        !position.speed.isFinite ||
        position.speed < 1.0)
      return false;
    final latitude = checkpoint.latitude!;
    final metersPerLatitude = 111132.0;
    final metersPerLongitude = 111320.0 * math.cos(latitude * math.pi / 180.0);
    final directionX =
        (predicted.secondPosition.longitude -
            predicted.firstPosition.longitude) *
        metersPerLongitude;
    final directionY =
        (predicted.secondPosition.latitude - predicted.firstPosition.latitude) *
        metersPerLatitude;
    final pointX =
        (position.longitude - predicted.longitude) * metersPerLongitude;
    final pointY = (position.latitude - predicted.latitude) * metersPerLatitude;
    final directionLength = math.sqrt(
      directionX * directionX + directionY * directionY,
    );
    if (directionLength < 1.0) return false;
    // Require the confirmation point to be at least five metres beyond the
    // predicted intercept in the travel direction, not merely a GPS jitter.
    final metresPast =
        (pointX * directionX + pointY * directionY) / directionLength;
    return metresPast >= 5.0;
  }

  _TrajectoryIntercept? _interceptBetween(
    CompetitionCheckpoint checkpoint,
    Position first,
    Position second,
  ) {
    final latitude = checkpoint.latitude!;
    final metersPerLatitude = 111132.0;
    final metersPerLongitude = 111320.0 * math.cos(latitude * math.pi / 180.0);
    final x1 = (first.longitude - checkpoint.longitude!) * metersPerLongitude;
    final y1 = (first.latitude - latitude) * metersPerLatitude;
    final x2 = (second.longitude - checkpoint.longitude!) * metersPerLongitude;
    final y2 = (second.latitude - latitude) * metersPerLatitude;
    final dx = x2 - x1, dy = y2 - y1;
    final lengthSquared = dx * dx + dy * dy;
    if (lengthSquared < 1.0) return null;
    final fraction = (-(x1 * dx + y1 * dy) / lengthSquared).clamp(0.0, 1.0);
    final x = x1 + dx * fraction, y = y1 + dy * fraction;
    final distance = math.sqrt(x * x + y * y);
    if (distance > finalInterceptToleranceMeters) return null;
    final elapsed = second.timestamp.difference(first.timestamp).inMilliseconds;
    return _TrajectoryIntercept(
      firstPosition: first,
      secondPosition: second,
      occurredAt: first.timestamp
          .add(Duration(milliseconds: (elapsed * fraction).round()))
          .toLocal(),
      latitude: latitude + y / metersPerLatitude,
      longitude: checkpoint.longitude! + x / metersPerLongitude,
      distanceMeters: distance,
      fraction: fraction,
    );
  }

  /// Calculates a finalized intercept using the confirmed closest approach
  /// sample and the first GPS sample after leaving the checkpoint acquisition
  /// radius. Unlike the provisional approach-only estimate, this segment
  /// includes data from after the checkpoint passage.
  _TrajectoryIntercept? _postCheckpointTrajectory(
    CompetitionCheckpoint checkpoint,
    _CheckpointCandidate candidate,
    Position postCheckpointPosition,
  ) {
    final first = candidate.best?.position;
    if (first == null) return null;
    final latitude = checkpoint.latitude!;
    final metersPerLatitude = 111132.0;
    final metersPerLongitude = 111320.0 * math.cos(latitude * math.pi / 180.0);
    final x1 = (first.longitude - checkpoint.longitude!) * metersPerLongitude;
    final y1 = (first.latitude - latitude) * metersPerLatitude;
    final x2 =
        (postCheckpointPosition.longitude - checkpoint.longitude!) *
        metersPerLongitude;
    final y2 = (postCheckpointPosition.latitude - latitude) * metersPerLatitude;
    final dx = x2 - x1, dy = y2 - y1;
    final lengthSquared = dx * dx + dy * dy;
    if (lengthSquared < 1.0) return null;
    final fraction = (-(x1 * dx + y1 * dy) / lengthSquared).clamp(0.0, 1.0);
    final x = x1 + dx * fraction, y = y1 + dy * fraction;
    final distance = math.sqrt(x * x + y * y);
    if (distance > finalInterceptToleranceMeters) return null;
    final elapsed = postCheckpointPosition.timestamp
        .difference(first.timestamp)
        .inMilliseconds;
    return _TrajectoryIntercept(
      firstPosition: first,
      secondPosition: postCheckpointPosition,
      occurredAt: first.timestamp
          .add(Duration(milliseconds: (elapsed * fraction).round()))
          .toLocal(),
      latitude: latitude + y / metersPerLatitude,
      longitude: checkpoint.longitude! + x / metersPerLongitude,
      distanceMeters: distance,
      fraction: fraction,
    );
  }

  static bool _headingMatches(
    CompetitionCheckpoint checkpoint,
    double heading,
  ) {
    final expectedHeading = checkpoint.heading;
    if (expectedHeading == null) return true;
    if (!heading.isFinite || heading < 0) return false;
    final difference = (heading - expectedHeading).abs() % 360;
    final smallestDifference = difference > 180 ? 360 - difference : difference;
    return smallestDifference <= headingHalfConeDegrees;
  }

  static Future<void> _ensureLocationAccess() async {
    if (!await Geolocator.isLocationServiceEnabled()) {
      throw const CheckpointDetectionException(
        'Turn on Location Services to detect checkpoints.',
      );
    }
    var permission = await Geolocator.checkPermission();
    if (permission == LocationPermission.denied) {
      permission = await Geolocator.requestPermission();
    }
    if (permission == LocationPermission.denied) {
      throw const CheckpointDetectionException(
        'Location access is required to detect checkpoints.',
      );
    }
    if (permission == LocationPermission.deniedForever) {
      throw const CheckpointDetectionException(
        'Location access is disabled. Enable it for RallyMaster Compete in Settings.',
      );
    }
  }
}

class CheckpointDetectionException implements Exception {
  const CheckpointDetectionException(this.message);
  final String message;
}

class _CheckpointCandidate {
  _PositionSample? best;
  var validProximitySamples = 0;
  var provisionalReported = false;
  _TrajectoryIntercept? provisionalTrajectory;
  CheckpointCrossing? finalCrossing;
  final List<CheckpointTelemetrySample> samples = [];
  final List<Position> headingValidSamples = [];

  void record(Position position, double distanceMeters) {
    samples.add(
      CheckpointTelemetrySample(
        capturedAt: position.timestamp.toLocal(),
        latitude: position.latitude,
        longitude: position.longitude,
        heading: position.heading,
        speed: position.speed,
        accuracy: position.accuracy,
        distanceToCheckpointMeters: distanceMeters,
      ),
    );
  }

  void consider(Position position, double distanceMeters) {
    headingValidSamples.add(position);
    if (best == null || distanceMeters < best!.distanceMeters) {
      best = _PositionSample(position, distanceMeters);
    }
  }
}

class _TrajectoryIntercept {
  const _TrajectoryIntercept({
    required this.firstPosition,
    required this.secondPosition,
    required this.occurredAt,
    required this.latitude,
    required this.longitude,
    required this.distanceMeters,
    required this.fraction,
  });
  final Position firstPosition;
  final Position secondPosition;
  final DateTime occurredAt;
  final double latitude;
  final double longitude;
  final double distanceMeters;
  final double fraction;
}

class _PositionSample {
  const _PositionSample(this.position, this.distanceMeters);
  final Position position;
  final double distanceMeters;
}
