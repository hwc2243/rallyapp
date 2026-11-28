import 'competition_route_package.dart';
import 'discovered_rally.dart';

/// The durable, resumable context for an in-progress competition route.
///
/// Crossings, time allowances, and telemetry live in their own route-keyed
/// stores. This object intentionally holds only the information needed to
/// restore that route without requiring a network request.
class CompetitionSession {
  const CompetitionSession({
    required this.rally,
    required this.route,
    required this.carNumber,
    this.entryId,
    this.deviceRole = 'PRIMARY',
    required this.routePackage,
    required this.runId,
    required this.startedAt,
    required this.lastActiveAt,
    required this.startConfirmed,
    required this.routeCompleted,
  });

  factory CompetitionSession.fromJson(Map<String, dynamic> json) {
    final rally = DiscoveredRally.fromJson(
      json['rally'] as Map<String, dynamic>,
    );
    final route = DiscoveredRoute.fromJson(
      json['route'] as Map<String, dynamic>,
    );
    return CompetitionSession(
      rally: rally,
      route: route,
      carNumber: (json['carNumber'] as num).toInt(),
      entryId: (json['entryId'] as num?)?.toInt(),
      deviceRole: json['deviceRole'] as String? ?? 'PRIMARY',
      routePackage: CompetitionRoutePackage.fromJson(
        json['routePackage'] as Map<String, dynamic>,
      ),
      // Sessions persisted before run IDs existed intentionally continue to
      // read their legacy route-keyed evidence.
      runId: json['runId'] as String? ?? 'legacy-${route.id}',
      startedAt: DateTime.fromMillisecondsSinceEpoch(
        (json['startedAtEpochMillis'] as num).toInt(),
      ),
      lastActiveAt: DateTime.fromMillisecondsSinceEpoch(
        (json['lastActiveAtEpochMillis'] as num).toInt(),
      ),
      startConfirmed: json['startConfirmed'] as bool? ?? false,
      routeCompleted: json['routeCompleted'] as bool? ?? false,
    );
  }

  final DiscoveredRally rally;
  final DiscoveredRoute route;
  final int carNumber;
  final int? entryId;
  final String deviceRole;
  final CompetitionRoutePackage routePackage;
  final String runId;
  final DateTime startedAt;
  final DateTime lastActiveAt;
  final bool startConfirmed;
  final bool routeCompleted;

  CompetitionSession copyWith({
    DateTime? lastActiveAt,
    bool? startConfirmed,
    bool? routeCompleted,
  }) => CompetitionSession(
    rally: rally,
    route: route,
    carNumber: carNumber,
    entryId: entryId,
    deviceRole: deviceRole,
    routePackage: routePackage,
    runId: runId,
    startedAt: startedAt,
    lastActiveAt: lastActiveAt ?? this.lastActiveAt,
    startConfirmed: startConfirmed ?? this.startConfirmed,
    routeCompleted: routeCompleted ?? this.routeCompleted,
  );

  Map<String, dynamic> toJson() => {
    'rally': rally.toJson(),
    'route': route.toJson(),
    'carNumber': carNumber,
    'entryId': entryId,
    'deviceRole': deviceRole,
    'routePackage': routePackage.toJson(),
    'runId': runId,
    'startedAtEpochMillis': startedAt.millisecondsSinceEpoch,
    'lastActiveAtEpochMillis': lastActiveAt.millisecondsSinceEpoch,
    'startConfirmed': startConfirmed,
    'routeCompleted': routeCompleted,
  };
}
