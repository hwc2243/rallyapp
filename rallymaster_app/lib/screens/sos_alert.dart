class SosAlert {
  const SosAlert({
    required this.id,
    required this.latitude,
    required this.longitude,
    this.routeId,
    this.routeName,
    this.carNumber,
    this.driverLastName,
    this.navigatorLastName,
    this.message,
  });

  factory SosAlert.fromJson(Map<String, dynamic> json) => SosAlert(
    id: (json['incidentId'] as num).toInt(),
    routeId: (json['routeId'] as num?)?.toInt(),
    routeName: json['routeName'] as String?,
    carNumber: (json['carNumber'] as num?)?.toInt(),
    driverLastName: json['driverLastName'] as String?,
    navigatorLastName: json['navigatorLastName'] as String?,
    message: json['message'] as String?,
    latitude: (json['latitude'] as num).toDouble(),
    longitude: (json['longitude'] as num).toDouble(),
  );

  final int id;
  final int? routeId;
  final String? routeName;
  final int? carNumber;
  final String? driverLastName;
  final String? navigatorLastName;
  final String? message;
  final double latitude;
  final double longitude;
}

/// Keeps an active SOS from reopening as the organizer navigates between
/// route actions, planning, and Live View during the same app session.
class SosAlertSession {
  static final Set<int> _shownIds = <int>{};

  static bool markShown(int incidentId) => _shownIds.add(incidentId);
}
