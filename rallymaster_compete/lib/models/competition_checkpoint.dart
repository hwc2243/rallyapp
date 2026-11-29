class CompetitionCheckpoint {
  const CompetitionCheckpoint({
    required this.id,
    required this.number,
    required this.routePosition,
    required this.segmentNumber,
    required this.type,
    required this.name,
    required this.latitude,
    required this.longitude,
    required this.heading,
    required this.distance,
    required this.notes,
    required this.carZeroIdealArrivalEpochMillis,
    this.nextSegmentCarZeroStartEpochMillis,
  });

  factory CompetitionCheckpoint.fromJson(Map<String, dynamic> json) =>
      CompetitionCheckpoint(
        id: (json['checkpointId'] as num).toInt(),
        number: (json['checkpointNumber'] as num?)?.toInt(),
        routePosition: (json['routePosition'] as num?)?.toInt(),
        segmentNumber: (json['segmentNumber'] as num?)?.toInt(),
        type: json['checkpointType'] as String? ?? 'CHECKPOINT',
        name: json['name'] as String?,
        latitude: (json['latitude'] as num?)?.toDouble(),
        longitude: (json['longitude'] as num?)?.toDouble(),
        heading: (json['heading'] as num?)?.toInt(),
        distance: (json['distance'] as num?)?.toDouble(),
        notes: json['notes'] as String?,
        carZeroIdealArrivalEpochMillis:
            (json['carZeroIdealArrivalEpochMillis'] as num?)?.toInt(),
        nextSegmentCarZeroStartEpochMillis:
            (json['nextSegmentCarZeroStartEpochMillis'] as num?)?.toInt(),
      );

  final int id;
  final int? number;
  final int? routePosition;
  final int? segmentNumber;
  final String type;
  final String? name;
  final double? latitude;
  final double? longitude;
  final int? heading;
  final double? distance;
  final String? notes;
  final int? carZeroIdealArrivalEpochMillis;
  final int? nextSegmentCarZeroStartEpochMillis;

  Map<String, dynamic> toJson() => {
    'checkpointId': id,
    'checkpointNumber': number,
    'routePosition': routePosition,
    'segmentNumber': segmentNumber,
    'checkpointType': type,
    'name': name,
    'latitude': latitude,
    'longitude': longitude,
    'heading': heading,
    'distance': distance,
    'notes': notes,
    'carZeroIdealArrivalEpochMillis': carZeroIdealArrivalEpochMillis,
    'nextSegmentCarZeroStartEpochMillis': nextSegmentCarZeroStartEpochMillis,
  };
}
