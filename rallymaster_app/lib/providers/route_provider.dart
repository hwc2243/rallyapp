import 'base/base_route_provider.dart';

import 'dart:convert';

import '../models/competitor_entry.dart';
import '../models/route_item_display.dart';
import '../models/route_plan_dto.dart';
import '../models/route_timing_plan_dto.dart';
import '../models/route_timing_plan_view.dart';
import '../models/route_dto.dart';
import '../models/competitor_telemetry_view.dart';
import '../models/competition_results_view.dart';

/// Application extension point for Route API operations.
///
/// This file is generated only when it does not already exist and is preserved
/// on subsequent service builds.
class RouteProvider extends BaseRouteProvider {
  RouteProvider({required super.httpClient, required super.tenantProvider});

  /// Retrieves the ordered items belonging to one route.  Route items are
  /// retained by the selected app session rather than reloaded by each screen.
  Future<List<RouteItemDisplay>> listRouteItems(int routeId) =>
      execute(() async {
        final response = await httpClient.get(
          '$resourcePath/$routeId/items',
          headers: requestHeaders,
        );
        httpClient.ensureSuccess(response);
        final values = jsonDecode(response.body) as List<dynamic>;
        return values
            .map(
              (value) =>
                  RouteItemDisplay.fromJson(value as Map<String, dynamic>),
            )
            .toList();
      });

  Future<RouteDto> copyRoute(
    int routeId, {
    required String name,
    double? defaultSpeed,
  }) => execute(() async {
    final response = await httpClient.post(
      '$resourcePath/$routeId/copy',
      headers: requestHeaders,
      body: {
        'name': name,
        if (defaultSpeed != null) 'defaultSpeed': defaultSpeed,
      },
    );
    httpClient.ensureSuccess(response);
    return RouteDto.fromJson(jsonDecode(response.body) as Map<String, dynamic>);
  });

  /// Replaces the editable plan for [routeId] in one server transaction.
  Future<RoutePlanDto> saveRoutePlan(int routeId, RoutePlanDto plan) =>
      execute(() async {
        final response = await httpClient.put(
          '$resourcePath/$routeId/items',
          headers: requestHeaders,
          body: plan.toJson(),
        );
        httpClient.ensureSuccess(response);
        return RoutePlanDto.fromJson(
          jsonDecode(response.body) as Map<String, dynamic>,
        );
      });

  /// Calculates and persists the server-authoritative car-zero timing plan.
  Future<RouteTimingPlanDto> calculateTimingPlan(int routeId) =>
      execute(() async {
        final response = await httpClient.post(
          '$resourcePath/$routeId/timing-plan',
          headers: requestHeaders,
        );
        httpClient.ensureSuccess(response);
        return RouteTimingPlanDto.fromJson(
          jsonDecode(response.body) as Map<String, dynamic>,
        );
      });

  Future<RouteTimingPlanView?> getTimingPlan(int routeId) => execute(() async {
    final response = await httpClient.get(
      '$resourcePath/$routeId/timing-plan',
      headers: requestHeaders,
    );
    if (response.statusCode == 404) return null;
    httpClient.ensureSuccess(response);
    return RouteTimingPlanView.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  });

  /// Publishes a route and records the shared password used by competitors
  /// later during registration. The password is never retained by the app.
  Future<RouteDto> publishRoute(int routeId, String? eventPassword) =>
      execute(() async {
        final response = await httpClient.put(
          '$resourcePath/$routeId/publish',
          headers: requestHeaders,
          body: {
            if (eventPassword != null && eventPassword.isNotEmpty)
              'eventPassword': eventPassword,
          },
        );
        httpClient.ensureSuccess(response);
        final published = RouteDto.fromJson(
          jsonDecode(response.body) as Map<String, dynamic>,
        );
        return published;
      });

  /// Lists the registered competitor teams for a route in the active organization.
  Future<List<CompetitorEntry>> listCompetitors(int routeId) =>
      execute(() async {
        final response = await httpClient.get(
          '$resourcePath/$routeId/competitors',
          headers: requestHeaders,
        );
        httpClient.ensureSuccess(response);
        final values = jsonDecode(response.body) as List<dynamic>;
        return values
            .map(
              (value) =>
                  CompetitorEntry.fromJson(value as Map<String, dynamic>),
            )
            .toList();
      });

  /// Retrieves the current, server-authoritative competitor standings.
  Future<CompetitionResultsView> getCompetitionResults(int routeId) =>
      execute(() async {
        final response = await httpClient.get(
          '$resourcePath/$routeId/results',
          headers: requestHeaders,
        );
        httpClient.ensureSuccess(response);
        return CompetitionResultsView.fromJson(
          jsonDecode(response.body) as Map<String, dynamic>,
        );
      });

  Future<Map<String, dynamic>> getCompetitionScoreboard(int routeId) =>
      execute(() async {
        final response = await httpClient.get(
          '$resourcePath/$routeId/scoreboard',
          headers: requestHeaders,
        );
        httpClient.ensureSuccess(response);
        return jsonDecode(response.body) as Map<String, dynamic>;
      });

  Future<void> resolveCompetitionResult(
    int routeId,
    int resultId, {
    required String decision,
    int? manualPoints,
    String? manualResult,
    String? reason,
  }) => execute(() async {
    final response = await httpClient.put(
      '$resourcePath/$routeId/results/$resultId/resolution',
      headers: requestHeaders,
      body: {
        'decision': decision,
        if (manualPoints != null) 'manualPoints': manualPoints,
        if (manualResult != null) 'manualResult': manualResult,
        if (reason != null && reason.isNotEmpty) 'reason': reason,
      },
    );
    httpClient.ensureSuccess(response);
  });

  Future<void> clearCompetitionResultResolution(int routeId, int resultId) =>
      execute(() async {
        final response = await httpClient.delete(
          '$resourcePath/$routeId/results/$resultId/resolution',
          headers: requestHeaders,
        );
        httpClient.ensureSuccess(response);
      });

  Future<void> finalizeCompetitionResults(int routeId) => execute(() async {
    final response = await httpClient.post(
      '$resourcePath/$routeId/results/finalize',
      headers: requestHeaders,
    );
    httpClient.ensureSuccess(response);
  });

  Future<void> dropCompetitionCheckpoint(
    int routeId,
    int checkpointId,
    String reason,
  ) => execute(() async {
    final response = await httpClient.post(
      '$resourcePath/$routeId/checkpoints/$checkpointId/drop',
      headers: requestHeaders,
      body: {'reason': reason},
    );
    httpClient.ensureSuccess(response);
  });

  /// Deletes a competitor registration from a route in the active organization.
  Future<void> deleteCompetitor(int routeId, int entryId) => execute(() async {
    final response = await httpClient.delete(
      '$resourcePath/$routeId/competitors/$entryId',
      headers: requestHeaders,
    );
    httpClient.ensureSuccess(response);
  });

  /// Retrieves all route checkpoints and every telemetry upload for one team.
  Future<CompetitorTelemetryView> getCompetitorTelemetry(
    int routeId,
    int entryId,
  ) => execute(() async {
    final response = await httpClient.get(
      '$resourcePath/$routeId/competitors/$entryId/telemetry',
      headers: requestHeaders,
    );
    httpClient.ensureSuccess(response);
    return CompetitorTelemetryView.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  });
}
