import 'dart:convert';

import 'package:http/http.dart' as http;

import '../models/competition_checkpoint.dart';
import '../models/checkpoint_crossing.dart';
import '../models/discovered_rally.dart';
import '../models/competition_route_package.dart';
import '../models/pending_result_submission.dart';

class CompetitionApiClient {
  CompetitionApiClient({http.Client? client})
    : _client = client ?? http.Client();

  static const defaultBaseUrl = String.fromEnvironment(
    'RALLYMASTER_COMPETE_API_BASE_URL',
    defaultValue: 'https://rallymaster.tigercraftsoftware.com',
  );

  final http.Client _client;

  Future<List<DiscoveredRally>> discover({
    required double latitude,
    required double longitude,
  }) async {
    final uri = Uri.parse(defaultBaseUrl)
        .resolve('/api/compete/events/discover')
        .replace(
          queryParameters: {
            'latitude': latitude.toString(),
            'longitude': longitude.toString(),
          },
        );
    final response = await _client.get(
      uri,
      headers: const {'Accept': 'application/json'},
    );
    if (response.statusCode != 200) {
      throw CompetitionApiException(response.statusCode);
    }
    final payload = jsonDecode(response.body) as List<dynamic>;
    return payload
        .map((value) => DiscoveredRally.fromJson(value as Map<String, dynamic>))
        .toList(growable: false);
  }

  Future<List<DiscoveredRoute>> activeRoutes(int rallyId) async {
    final uri = Uri.parse(defaultBaseUrl)
        .resolve('/api/compete/events/$rallyId/routes');
    final response = await _client.get(
      uri,
      headers: const {'Accept': 'application/json'},
    );
    if (response.statusCode != 200) {
      throw CompetitionApiException(response.statusCode);
    }
    final payload = jsonDecode(response.body) as List<dynamic>;
    return payload
        .map((value) => DiscoveredRoute.fromJson(value as Map<String, dynamic>))
        .toList(growable: false);
  }

  Future<CompetitionAuthentication> authenticate({
    required int rallyId,
    required String password,
  }) async {
    final response = await _client.post(
      Uri.parse(defaultBaseUrl).resolve('/api/compete/authenticate'),
      headers: const {
        'Accept': 'application/json',
        'Content-Type': 'application/json',
      },
      body: jsonEncode({'rallyId': rallyId, 'password': password}),
    );
    if (response.statusCode != 200) {
      throw CompetitionApiException(response.statusCode);
    }
    return CompetitionAuthentication.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<CompetitionRegistration> register({
    required int rallyId,
    required int routeId,
    required String registrationToken,
    required String driverFirstName,
    required String driverLastName,
    required String navigatorFirstName,
    required String navigatorLastName,
    required int carNumber,
    required String deviceId,
  }) async {
    final response = await _client.post(
      Uri.parse(defaultBaseUrl).resolve('/api/compete/registrations'),
      headers: const {
        'Accept': 'application/json',
        'Content-Type': 'application/json',
      },
      body: jsonEncode({
        'rallyId': rallyId,
        'routeId': routeId,
        'registrationToken': registrationToken,
        'driverFirstName': driverFirstName,
        'driverLastName': driverLastName,
        'navigatorFirstName': navigatorFirstName,
        'navigatorLastName': navigatorLastName,
        'carNumber': carNumber,
        'deviceId': deviceId,
      }),
    );
    if (response.statusCode != 201) {
      throw CompetitionApiException(response.statusCode);
    }
    return CompetitionRegistration.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<CompetitionRegistration?> existingRegistration({
    required int routeId,
    required String deviceId,
  }) async {
    final response = await _client.get(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/registrations/routes/$routeId'),
      headers: {
        'Accept': 'application/json',
        'X-Competition-Device-Id': deviceId,
      },
    );
    if (response.statusCode == 404 || response.statusCode == 401) return null;
    if (response.statusCode != 200) {
      throw CompetitionApiException(response.statusCode);
    }
    return CompetitionRegistration.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<CompetitionRegistration?> recoverCredential({
    required int routeId,
    required String deviceId,
  }) async {
    final response = await _client.post(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/registrations/routes/$routeId/credential'),
      headers: {
        'Accept': 'application/json',
        'X-Competition-Device-Id': deviceId,
      },
    );
    if (response.statusCode == 404) return null;
    if (response.statusCode != 200)
      throw CompetitionApiException(response.statusCode, response.body);
    return CompetitionRegistration.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  /// Gets this device's latest registration for the rally to prefill a new
  /// route/day registration. A response here is not a registration for the
  /// currently selected route.
  Future<CompetitionRegistration?> mostRecentRallyRegistration({
    required int rallyId,
    required String deviceId,
  }) async {
    final response = await _client.get(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/registrations/rallies/$rallyId/most-recent'),
      headers: {
        'Accept': 'application/json',
        'X-Competition-Device-Id': deviceId,
      },
    );
    if (response.statusCode == 404 || response.statusCode == 401) return null;
    if (response.statusCode != 200) {
      throw CompetitionApiException(response.statusCode);
    }
    return CompetitionRegistration.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<void> reregister({
    required int entryId,
    required String deviceId,
  }) async {
    final response = await _client.delete(
      Uri.parse(defaultBaseUrl).resolve('/api/compete/registrations/$entryId'),
      headers: {'X-Competition-Device-Id': deviceId},
    );
    if (response.statusCode != 204) {
      throw CompetitionApiException(response.statusCode, response.body);
    }
  }

  Future<CompetitionBackupPairing> createBackupPairing({
    required int entryId,
    required String credential,
  }) async {
    final response = await _client.post(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/registrations/$entryId/backup-pairing'),
      headers: {
        'Accept': 'application/json',
        'Authorization': 'Bearer $credential',
      },
    );
    if (response.statusCode != 200) {
      throw CompetitionApiException(response.statusCode, response.body);
    }
    return CompetitionBackupPairing.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<void> removeBackupDevice({
    required int entryId,
    required String credential,
  }) async {
    final response = await _client.delete(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/registrations/$entryId/backup-device'),
      headers: {'Authorization': 'Bearer $credential'},
    );
    if (response.statusCode != 204) {
      throw CompetitionApiException(response.statusCode, response.body);
    }
  }

  Future<CompetitionBackupPairing> redeemBackupPairing({
    required String pairingCode,
    required String deviceId,
  }) async {
    final response = await _client.post(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/registrations/backup-pairings/redeem'),
      headers: const {
        'Accept': 'application/json',
        'Content-Type': 'application/json',
      },
      body: jsonEncode({'pairingCode': pairingCode, 'deviceId': deviceId}),
    );
    if (response.statusCode != 200) {
      throw CompetitionApiException(response.statusCode, response.body);
    }
    return CompetitionBackupPairing.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<List<CompetitionCheckpoint>> downloadCheckpoints({
    required int routeId,
    required String credential,
  }) async {
    final response = await _client.get(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/routes/$routeId/checkpoints'),
      headers: {
        'Accept': 'application/json',
        'Authorization': 'Bearer $credential',
      },
    );
    if (response.statusCode != 200) {
      throw CompetitionApiException(response.statusCode);
    }
    final payload = jsonDecode(response.body) as List<dynamic>;
    return payload
        .map(
          (value) =>
              CompetitionCheckpoint.fromJson(value as Map<String, dynamic>),
        )
        .toList(growable: false);
  }

  Future<CompetitionRoutePackage> downloadRoutePackage({
    required int routeId,
    required String credential,
  }) async {
    final response = await _client.get(
      Uri.parse(defaultBaseUrl).resolve('/api/compete/routes/$routeId/package'),
      headers: {
        'Accept': 'application/json',
        'Authorization': 'Bearer $credential',
      },
    );
    if (response.statusCode != 200) {
      throw CompetitionApiException(response.statusCode);
    }
    return CompetitionRoutePackage.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<CompetitionScoreboard> scoreboard({
    required int routeId,
    required String credential,
  }) async {
    final response = await _client.get(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/routes/$routeId/scoreboard'),
      headers: {
        'Accept': 'application/json',
        'Authorization': 'Bearer $credential',
      },
    );
    if (response.statusCode != 200)
      throw CompetitionApiException(response.statusCode);
    return CompetitionScoreboard.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<void> reportLiveLocation({
    required int routeId,
    required String credential,
    required DateTime recordedAt,
    required double latitude,
    required double longitude,
    required double heading,
    required double speed,
    required double accuracy,
  }) async {
    final response = await _client.post(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/routes/$routeId/live-location'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $credential',
      },
      body: jsonEncode({
        'recordedAtEpochMillis': recordedAt.millisecondsSinceEpoch,
        'latitude': latitude,
        'longitude': longitude,
        'heading': heading,
        'speed': speed,
        'accuracy': accuracy,
      }),
    );
    if (response.statusCode != 204)
      throw CompetitionApiException(response.statusCode, response.body);
  }

  Future<void> requestSos({
    required int routeId,
    required String credential,
    required String incidentId,
    required DateTime occurredAt,
    required double latitude,
    required double longitude,
    String? message,
  }) async {
    final response = await _client.post(
      Uri.parse(defaultBaseUrl).resolve('/api/compete/routes/$routeId/sos'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $credential',
      },
      body: jsonEncode({
        'incidentId': incidentId,
        'occurredAtEpochMillis': occurredAt.millisecondsSinceEpoch,
        'latitude': latitude,
        'longitude': longitude,
        'message': message,
      }),
    );
    if (response.statusCode != 204) {
      throw CompetitionApiException(response.statusCode, response.body);
    }
  }

  Future<List<Map<String, dynamic>>> sosStatus({
    required int routeId,
    required String credential,
  }) async {
    final response = await _client.get(
      Uri.parse(defaultBaseUrl).resolve('/api/compete/routes/$routeId/sos'),
      headers: {
        'Accept': 'application/json',
        'Authorization': 'Bearer $credential',
      },
    );
    if (response.statusCode != 200)
      throw CompetitionApiException(response.statusCode, response.body);
    return (jsonDecode(response.body) as List)
        .map((value) => Map<String, dynamic>.from(value as Map))
        .toList();
  }

  Future<void> confirmSos({
    required int routeId,
    required int incidentId,
    required String credential,
  }) async {
    final response = await _client.post(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/routes/$routeId/sos/$incidentId/confirm'),
      headers: {'Authorization': 'Bearer $credential'},
    );
    if (response.statusCode != 204)
      throw CompetitionApiException(response.statusCode, response.body);
  }

  Future<List<Map<String, dynamic>>> routeAlerts({
    required int routeId,
    required String credential,
  }) async {
    final response = await _client.get(
      Uri.parse(defaultBaseUrl).resolve('/api/compete/routes/$routeId/alerts'),
      headers: {
        'Accept': 'application/json',
        'Authorization': 'Bearer $credential',
      },
    );
    if (response.statusCode != 200) {
      throw CompetitionApiException(response.statusCode, response.body);
    }
    return (jsonDecode(response.body) as List)
        .map((value) => Map<String, dynamic>.from(value as Map))
        .toList();
  }

  Future<void> acknowledgeRouteAlert({
    required int routeId,
    required int alertId,
    required String credential,
  }) async {
    final response = await _client.post(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/routes/$routeId/alerts/$alertId/acknowledge'),
      headers: {'Authorization': 'Bearer $credential'},
    );
    if (response.statusCode != 204) {
      throw CompetitionApiException(response.statusCode, response.body);
    }
  }

  Future<CompetitionTelemetryUploadResult> uploadTelemetry({
    required int routeId,
    required String credential,
    required Iterable<CheckpointCrossing> crossings,
  }) async {
    final response = await _client.post(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/routes/$routeId/telemetry'),
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $credential',
      },
      body: jsonEncode({
        'checkpoints': crossings
            .where((crossing) => crossing.isFinal)
            .map(_telemetryRecord)
            .whereType<Map<String, Object?>>()
            .toList(growable: false),
      }),
    );
    if (response.statusCode != 201) {
      throw CompetitionApiException(response.statusCode, response.body);
    }
    return CompetitionTelemetryUploadResult.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<String> submitResult({
    required int routeId,
    required String credential,
    required PendingResultSubmission result,
  }) async {
    final response = await _client.post(
      Uri.parse(defaultBaseUrl).resolve('/api/compete/routes/$routeId/results'),
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $credential',
      },
      body: jsonEncode({
        'submissionId': result.submissionId,
        'checkpointId': result.checkpointId,
        'actualArrival': result.actualArrival.toUtc().toIso8601String(),
        'timingPlanVersion': result.timingPlanVersion,
        'calculationVersion': '1',
        'clientExpectedArrivalEpochMillis': result.expectedArrival
            .toUtc()
            .millisecondsSinceEpoch,
        'clientAppliedTaMillis': result.appliedTaMillis,
        'clientVarianceMillis': result.varianceMillis,
        'clientPoints': result.points,
        'clientResult': result.result,
      }),
    );
    if (response.statusCode != 200)
      throw CompetitionApiException(response.statusCode, response.body);
    return (jsonDecode(response.body) as Map<String, dynamic>)['status']
        as String;
  }

  Future<void> submitBackupEvidence({
    required int routeId,
    required String credential,
    required CheckpointCrossing crossing,
    required int appliedTaMillis,
    required int? clientPoints,
  }) async {
    final response = await _client.post(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/routes/$routeId/backup-evidence'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $credential',
      },
      body: jsonEncode({
        'submissionId':
            '${crossing.checkpointId}-${crossing.occurredAt.toUtc().millisecondsSinceEpoch}',
        'checkpointId': crossing.checkpointId,
        'actualArrivalEpochMillis': crossing.occurredAt
            .toUtc()
            .millisecondsSinceEpoch,
        'primaryAppliedTaMillis': appliedTaMillis,
        'clientPoints': clientPoints,
      }),
    );
    if (response.statusCode != 204)
      throw CompetitionApiException(response.statusCode, response.body);
  }

  Future<void> saveTimeAllowanceSnapshot({
    required int routeId,
    required String credential,
    required int checkpointId,
    required int amountMillis,
  }) async {
    final response = await _client.put(
      Uri.parse(defaultBaseUrl)
          .resolve('/api/compete/routes/$routeId/time-allowance-snapshot'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $credential',
      },
      body: jsonEncode({
        'checkpointId': checkpointId,
        'amountMillis': amountMillis,
      }),
    );
    if (response.statusCode != 204)
      throw CompetitionApiException(response.statusCode, response.body);
  }

  Map<String, Object?>? _telemetryRecord(CheckpointCrossing crossing) {
    if (!_finiteAll([
      crossing.interceptLatitude,
      crossing.interceptLongitude,
      crossing.heading,
      crossing.speed,
      crossing.accuracyMeters,
      crossing.closestDistanceMeters,
    ]))
      return null;
    final samples = crossing.samples
        .where(
          (sample) => _finiteAll([
            sample.latitude,
            sample.longitude,
            sample.heading,
            sample.speed,
            sample.accuracy,
            sample.distanceToCheckpointMeters,
          ]),
        )
        .map((sample) => sample.toJson())
        .toList(growable: false);
    if (samples.isEmpty) return null;
    return {
      'checkpointId': crossing.checkpointId,
      'occurredAt': crossing.occurredAt.toUtc().toIso8601String(),
      'interceptLatitude': crossing.interceptLatitude,
      'interceptLongitude': crossing.interceptLongitude,
      'interceptHeading': crossing.heading,
      'interceptSpeed': crossing.speed,
      'interceptAccuracy': crossing.accuracyMeters,
      'closestDistanceMeters': crossing.closestDistanceMeters,
      'samples': samples,
    };
  }

  bool _finiteAll(Iterable<double> values) =>
      values.every((value) => value.isFinite);

  void dispose() => _client.close();
}

class CompetitionApiException implements Exception {
  const CompetitionApiException(this.statusCode, [this.responseBody]);

  final int statusCode;
  final String? responseBody;

  @override
  String toString() => 'Competition API request failed ($statusCode).';
}

class CompetitionAuthentication {
  const CompetitionAuthentication({required this.registrationToken});

  factory CompetitionAuthentication.fromJson(Map<String, dynamic> json) =>
      CompetitionAuthentication(
        registrationToken: json['registrationToken'] as String,
      );

  final String registrationToken;
}

class CompetitionScoreboard {
  const CompetitionScoreboard({
    required this.finalResults,
    required this.checkpoints,
    required this.competitors,
  });
  factory CompetitionScoreboard.fromJson(Map<String, dynamic> json) =>
      CompetitionScoreboard(
        finalResults: json['finalResults'] as bool? ?? false,
        checkpoints: (json['checkpoints'] as List<dynamic>? ?? const [])
            .map(
              (value) =>
                  (value as Map<String, dynamic>)['checkpointNumber'] as num,
            )
            .map((value) => value.toInt())
            .toList(growable: false),
        competitors: (json['competitors'] as List<dynamic>? ?? const [])
            .map(
              (value) => CompetitionScoreboardRow.fromJson(
                value as Map<String, dynamic>,
              ),
            )
            .toList(growable: false),
      );
  final bool finalResults;
  final List<int> checkpoints;
  final List<CompetitionScoreboardRow> competitors;
}

class CompetitionScoreboardRow {
  const CompetitionScoreboardRow({
    required this.carNumber,
    required this.points,
    required this.totalPoints,
  });
  factory CompetitionScoreboardRow.fromJson(Map<String, dynamic> json) =>
      CompetitionScoreboardRow(
        carNumber: (json['carNumber'] as num?)?.toInt(),
        points: (json['points'] as List<dynamic>? ?? const [])
            .map((value) => (value as num?)?.toInt())
            .toList(growable: false),
        totalPoints: (json['totalPoints'] as num?)?.toInt() ?? 0,
      );
  final int? carNumber;
  final List<int?> points;
  final int totalPoints;
}

class CompetitionRegistration {
  const CompetitionRegistration({
    required this.entryId,
    required this.carNumber,
    this.deviceRole = 'PRIMARY',
    this.driverFirstName,
    this.driverLastName,
    this.navigatorFirstName,
    this.navigatorLastName,
    this.rallyStartEpochMillis,
    this.deviceCredential,
  });

  factory CompetitionRegistration.fromJson(Map<String, dynamic> json) =>
      CompetitionRegistration(
        entryId: (json['entryId'] as num).toInt(),
        carNumber: (json['carNumber'] as num).toInt(),
        deviceRole: json['deviceRole'] as String? ?? 'PRIMARY',
        driverFirstName: json['driverFirstName'] as String?,
        driverLastName: json['driverLastName'] as String?,
        navigatorFirstName: json['navigatorFirstName'] as String?,
        navigatorLastName: json['navigatorLastName'] as String?,
        rallyStartEpochMillis: (json['rallyStartEpochMillis'] as num?)?.toInt(),
        deviceCredential: json['deviceCredential'] as String?,
      );

  final int entryId;
  final int carNumber;
  final String deviceRole;
  final String? driverFirstName;
  final String? driverLastName;
  final String? navigatorFirstName;
  final String? navigatorLastName;
  final int? rallyStartEpochMillis;
  final String? deviceCredential;
}

class CompetitionBackupPairing {
  const CompetitionBackupPairing({
    required this.entryId,
    required this.rallyId,
    required this.rallyName,
    required this.rallyDate,
    required this.routeId,
    required this.routeName,
    required this.carNumber,
    this.driverFirstName,
    this.driverLastName,
    this.navigatorFirstName,
    this.navigatorLastName,
    this.rallyStartEpochMillis,
    this.deviceCredential,
    this.pairingCode,
    this.expiresAtEpochMillis,
  });

  factory CompetitionBackupPairing.fromJson(Map<String, dynamic> json) =>
      CompetitionBackupPairing(
        entryId: (json['entryId'] as num).toInt(),
        rallyId: (json['rallyId'] as num).toInt(),
        rallyName: json['rallyName'] as String? ?? 'Unnamed rally',
        rallyDate: json['rallyDate'] as String? ?? '',
        routeId: (json['routeId'] as num).toInt(),
        routeName: json['routeName'] as String? ?? 'Unnamed route',
        carNumber: (json['carNumber'] as num).toInt(),
        driverFirstName: json['driverFirstName'] as String?,
        driverLastName: json['driverLastName'] as String?,
        navigatorFirstName: json['navigatorFirstName'] as String?,
        navigatorLastName: json['navigatorLastName'] as String?,
        rallyStartEpochMillis: (json['rallyStartEpochMillis'] as num?)?.toInt(),
        deviceCredential: json['deviceCredential'] as String?,
        pairingCode: json['pairingCode'] as String?,
        expiresAtEpochMillis: (json['expiresAtEpochMillis'] as num?)?.toInt(),
      );

  final int entryId;
  final int rallyId;
  final String rallyName;
  final String rallyDate;
  final int routeId;
  final String routeName;
  final int carNumber;
  final String? driverFirstName;
  final String? driverLastName;
  final String? navigatorFirstName;
  final String? navigatorLastName;
  final int? rallyStartEpochMillis;
  final String? deviceCredential;
  final String? pairingCode;
  final int? expiresAtEpochMillis;
}

class CompetitionTelemetryUploadResult {
  const CompetitionTelemetryUploadResult({
    required this.accepted,
    required this.alreadyUploaded,
  });

  factory CompetitionTelemetryUploadResult.fromJson(
    Map<String, dynamic> json,
  ) => CompetitionTelemetryUploadResult(
    accepted: (json['accepted'] as num).toInt(),
    alreadyUploaded: (json['alreadyUploaded'] as num).toInt(),
  );

  final int accepted;
  final int alreadyUploaded;
}
