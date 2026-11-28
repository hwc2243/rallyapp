class CompetitorTelemetryView {
  const CompetitorTelemetryView({
    required this.entryId,
    required this.carNumber,
    required this.acquisitionRadiusMeters,
    required this.checkpoints,
    required this.telemetry,
  });

  factory CompetitorTelemetryView.fromJson(Map<String, dynamic> json) =>
      CompetitorTelemetryView(
        entryId: json['entryId'] as int,
        carNumber: json['carNumber'] as int?,
        acquisitionRadiusMeters:
            (json['acquisitionRadiusMeters'] as num?)?.toDouble() ?? 150,
        checkpoints: (json['checkpoints'] as List<dynamic>? ?? const [])
            .map(
              (value) =>
                  TelemetryCheckpoint.fromJson(value as Map<String, dynamic>),
            )
            .toList(),
        telemetry: (json['telemetry'] as List<dynamic>? ?? const [])
            .map(
              (value) =>
                  TelemetryRecord.fromJson(value as Map<String, dynamic>),
            )
            .toList(),
      );

  final int entryId;
  final int? carNumber;
  final double acquisitionRadiusMeters;
  final List<TelemetryCheckpoint> checkpoints;
  final List<TelemetryRecord> telemetry;
}

class TelemetryCheckpoint {
  const TelemetryCheckpoint({
    required this.id,
    this.number,
    this.type,
    this.name,
    this.latitude,
    this.longitude,
    this.heading,
  });
  factory TelemetryCheckpoint.fromJson(Map<String, dynamic> json) =>
      TelemetryCheckpoint(
        id: json['checkpointId'] as int,
        number: json['checkpointNumber'] as int?,
        type: json['checkpointType'] as String?,
        name: json['checkpointName'] as String?,
        latitude: (json['latitude'] as num?)?.toDouble(),
        longitude: (json['longitude'] as num?)?.toDouble(),
        heading: json['heading'] as int?,
      );
  final int id;
  final int? number;
  final String? type;
  final String? name;
  final double? latitude;
  final double? longitude;
  final int? heading;
  String get label =>
      'CHKPT ${number ?? '—'}${type == null ? '' : ' - $type'}${name == null || name!.isEmpty ? '' : ': $name'}';
}

class TelemetryRecord {
  const TelemetryRecord({
    required this.checkpointId,
    this.occurredAt,
    this.interceptLatitude,
    this.interceptLongitude,
    required this.samples,
  });
  factory TelemetryRecord.fromJson(Map<String, dynamic> json) =>
      TelemetryRecord(
        checkpointId: json['checkpointId'] as int,
        occurredAt: json['occurredAt'] as String?,
        interceptLatitude: (json['interceptLatitude'] as num?)?.toDouble(),
        interceptLongitude: (json['interceptLongitude'] as num?)?.toDouble(),
        samples: (json['samples'] as List<dynamic>? ?? const [])
            .map(
              (value) =>
                  TelemetrySample.fromJson(value as Map<String, dynamic>),
            )
            .toList(),
      );
  final int checkpointId;
  final String? occurredAt;
  final double? interceptLatitude;
  final double? interceptLongitude;
  final List<TelemetrySample> samples;
}

class TelemetrySample {
  const TelemetrySample({this.latitude, this.longitude});
  factory TelemetrySample.fromJson(Map<String, dynamic> json) =>
      TelemetrySample(
        latitude: (json['latitude'] as num?)?.toDouble(),
        longitude: (json['longitude'] as num?)?.toDouble(),
      );
  final double? latitude;
  final double? longitude;
}
