class CheckpointTelemetrySample {
  const CheckpointTelemetrySample({
    required this.capturedAt,
    required this.latitude,
    required this.longitude,
    required this.heading,
    required this.speed,
    required this.accuracy,
    required this.distanceToCheckpointMeters,
  });

  factory CheckpointTelemetrySample.fromJson(Map<String, dynamic> json) =>
      CheckpointTelemetrySample(
        capturedAt: DateTime.parse(json['capturedAt'] as String).toLocal(),
        latitude: (json['latitude'] as num).toDouble(),
        longitude: (json['longitude'] as num).toDouble(),
        heading: (json['heading'] as num).toDouble(),
        speed: (json['speed'] as num).toDouble(),
        accuracy: (json['accuracy'] as num).toDouble(),
        distanceToCheckpointMeters: (json['distanceToCheckpointMeters'] as num)
            .toDouble(),
      );

  final DateTime capturedAt;
  final double latitude;
  final double longitude;
  final double heading;
  final double speed;
  final double accuracy;
  final double distanceToCheckpointMeters;

  Map<String, dynamic> toJson() => {
    'capturedAt': capturedAt.toUtc().toIso8601String(),
    'latitude': latitude,
    'longitude': longitude,
    'heading': heading,
    'speed': speed,
    'accuracy': accuracy,
    'distanceToCheckpointMeters': distanceToCheckpointMeters,
  };
}

class CheckpointCrossing {
  const CheckpointCrossing({
    required this.checkpointId,
    required this.occurredAt,
    required this.closestDistanceMeters,
    required this.accuracyMeters,
    required this.heading,
    required this.speed,
    required this.interceptLatitude,
    required this.interceptLongitude,
    required this.samples,
    this.trajectoryOccurredAt,
    this.trajectoryLatitude,
    this.trajectoryLongitude,
    this.trajectoryClosestDistanceMeters,
    this.finalTrajectoryOccurredAt,
    this.finalTrajectoryLatitude,
    this.finalTrajectoryLongitude,
    this.finalTrajectoryClosestDistanceMeters,
    this.isFinal = true,
  });

  factory CheckpointCrossing.fromJson(
    Map<String, dynamic> json,
  ) => CheckpointCrossing(
    checkpointId: (json['checkpointId'] as num).toInt(),
    occurredAt: DateTime.parse(json['occurredAt'] as String).toLocal(),
    closestDistanceMeters: (json['closestDistanceMeters'] as num).toDouble(),
    accuracyMeters: (json['accuracyMeters'] as num).toDouble(),
    heading: (json['heading'] as num).toDouble(),
    speed: (json['speed'] as num?)?.toDouble() ?? 0.0,
    interceptLatitude: (json['interceptLatitude'] as num?)?.toDouble() ?? 0.0,
    interceptLongitude: (json['interceptLongitude'] as num?)?.toDouble() ?? 0.0,
    samples: (json['samples'] as List<dynamic>? ?? const [])
        .map(
          (sample) => CheckpointTelemetrySample.fromJson(
            sample as Map<String, dynamic>,
          ),
        )
        .toList(growable: false),
    trajectoryOccurredAt: json['trajectoryOccurredAt'] == null
        ? null
        : DateTime.parse(json['trajectoryOccurredAt'] as String).toLocal(),
    trajectoryLatitude: (json['trajectoryLatitude'] as num?)?.toDouble(),
    trajectoryLongitude: (json['trajectoryLongitude'] as num?)?.toDouble(),
    trajectoryClosestDistanceMeters:
        (json['trajectoryClosestDistanceMeters'] as num?)?.toDouble(),
    finalTrajectoryOccurredAt: json['finalTrajectoryOccurredAt'] == null
        ? null
        : DateTime.parse(json['finalTrajectoryOccurredAt'] as String).toLocal(),
    finalTrajectoryLatitude: (json['finalTrajectoryLatitude'] as num?)
        ?.toDouble(),
    finalTrajectoryLongitude: (json['finalTrajectoryLongitude'] as num?)
        ?.toDouble(),
    finalTrajectoryClosestDistanceMeters:
        (json['finalTrajectoryClosestDistanceMeters'] as num?)?.toDouble(),
    isFinal: json['isFinal'] as bool? ?? true,
  );

  final int checkpointId;
  final DateTime occurredAt;
  final double closestDistanceMeters;
  final double accuracyMeters;
  final double heading;
  final double speed;
  final double interceptLatitude;
  final double interceptLongitude;
  final List<CheckpointTelemetrySample> samples;
  final DateTime? trajectoryOccurredAt;
  final double? trajectoryLatitude;
  final double? trajectoryLongitude;
  final double? trajectoryClosestDistanceMeters;
  final DateTime? finalTrajectoryOccurredAt;
  final double? finalTrajectoryLatitude;
  final double? finalTrajectoryLongitude;
  final double? finalTrajectoryClosestDistanceMeters;
  final bool isFinal;

  /// Preserves the authoritative crossing calculation while refreshing its
  /// diagnostic GPS evidence after the vehicle leaves the acquisition radius.
  CheckpointCrossing withSamples(List<CheckpointTelemetrySample> value) =>
      CheckpointCrossing(
        checkpointId: checkpointId,
        occurredAt: occurredAt,
        closestDistanceMeters: closestDistanceMeters,
        accuracyMeters: accuracyMeters,
        heading: heading,
        speed: speed,
        interceptLatitude: interceptLatitude,
        interceptLongitude: interceptLongitude,
        samples: List.unmodifiable(value),
        trajectoryOccurredAt: trajectoryOccurredAt,
        trajectoryLatitude: trajectoryLatitude,
        trajectoryLongitude: trajectoryLongitude,
        trajectoryClosestDistanceMeters: trajectoryClosestDistanceMeters,
        finalTrajectoryOccurredAt: finalTrajectoryOccurredAt,
        finalTrajectoryLatitude: finalTrajectoryLatitude,
        finalTrajectoryLongitude: finalTrajectoryLongitude,
        finalTrajectoryClosestDistanceMeters:
            finalTrajectoryClosestDistanceMeters,
        isFinal: isFinal,
      );

  Map<String, dynamic> toJson() => {
    'checkpointId': checkpointId,
    'occurredAt': occurredAt.toUtc().toIso8601String(),
    'closestDistanceMeters': closestDistanceMeters,
    'accuracyMeters': accuracyMeters,
    'heading': heading,
    'speed': speed,
    'interceptLatitude': interceptLatitude,
    'interceptLongitude': interceptLongitude,
    'samples': samples.map((sample) => sample.toJson()).toList(),
    if (trajectoryOccurredAt != null)
      'trajectoryOccurredAt': trajectoryOccurredAt!.toUtc().toIso8601String(),
    if (trajectoryLatitude != null) 'trajectoryLatitude': trajectoryLatitude,
    if (trajectoryLongitude != null) 'trajectoryLongitude': trajectoryLongitude,
    if (trajectoryClosestDistanceMeters != null)
      'trajectoryClosestDistanceMeters': trajectoryClosestDistanceMeters,
    if (finalTrajectoryOccurredAt != null)
      'finalTrajectoryOccurredAt': finalTrajectoryOccurredAt!
          .toUtc()
          .toIso8601String(),
    if (finalTrajectoryLatitude != null)
      'finalTrajectoryLatitude': finalTrajectoryLatitude,
    if (finalTrajectoryLongitude != null)
      'finalTrajectoryLongitude': finalTrajectoryLongitude,
    if (finalTrajectoryClosestDistanceMeters != null)
      'finalTrajectoryClosestDistanceMeters':
          finalTrajectoryClosestDistanceMeters,
    'isFinal': isFinal,
  };
}
