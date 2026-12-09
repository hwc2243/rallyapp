class PendingSos {
  const PendingSos({
    required this.incidentId,
    required this.occurredAt,
    required this.latitude,
    required this.longitude,
    this.message,
  });

  factory PendingSos.fromJson(Map<String, dynamic> json) => PendingSos(
    incidentId: json['incidentId'] as String,
    occurredAt: DateTime.parse(json['occurredAt'] as String),
    latitude: (json['latitude'] as num).toDouble(),
    longitude: (json['longitude'] as num).toDouble(),
    message: json['message'] as String?,
  );

  final String incidentId;
  final DateTime occurredAt;
  final double latitude;
  final double longitude;
  final String? message;

  Map<String, dynamic> toJson() => {
    'incidentId': incidentId,
    'occurredAt': occurredAt.toUtc().toIso8601String(),
    'latitude': latitude,
    'longitude': longitude,
    'message': message,
  };
}
