import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:rallymaster_compete/models/competition_checkpoint.dart';
import 'package:rallymaster_compete/models/competition_route_package.dart';
import 'package:rallymaster_compete/models/competition_session.dart';
import 'package:rallymaster_compete/models/discovered_rally.dart';
import 'package:rallymaster_compete/services/competition_session_store.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  CompetitionSession buildSession({required DateTime startedAt}) =>
      CompetitionSession(
        rally: const DiscoveredRally(
          id: 10,
          name: 'Fall Rally',
          date: '2026-11-17',
        ),
        route: const DiscoveredRoute(id: 20, name: 'North Loop'),
        carNumber: 5,
        runId: 'test-run',
        routePackage: CompetitionRoutePackage(
          routeId: 20,
          rallyId: 10,
          timingPlanVersion: 3,
          carZeroStartEpochMillis: 123456789,
          timeZone: 'America/New_York',
          distanceUnit: 'MILES',
          scoringUnit: 'SECONDS',
          carStartIntervalMillis: 60000,
          maximumCheckpointScore: 100,
          acquisitionRadiusMeters: 150,
          checkpoints: const [
            CompetitionCheckpoint(
              id: 30,
              number: 1,
              routePosition: 1,
              segmentNumber: 0,
              type: 'START',
              name: 'Start',
              latitude: 40.0,
              longitude: -75.0,
              heading: null,
              distance: 0,
              notes: null,
              carZeroIdealArrivalEpochMillis: 123456789,
            ),
          ],
        ),
        startedAt: startedAt,
        lastActiveAt: startedAt.add(const Duration(seconds: 1)),
        startConfirmed: true,
        routeCompleted: true,
      );

  test('competition session preserves its offline route package', () {
    final session = buildSession(
      startedAt: DateTime.fromMillisecondsSinceEpoch(123456000),
    );

    final restored = CompetitionSession.fromJson(session.toJson());

    expect(restored.rally.id, 10);
    expect(restored.route.id, 20);
    expect(restored.carNumber, 5);
    expect(restored.runId, 'test-run');
    expect(restored.startConfirmed, isTrue);
    expect(restored.routeCompleted, isTrue);
    expect(restored.routePackage.acquisitionRadiusMeters, 150);
    expect(restored.routePackage.checkpoints.single.type, 'START');
  });

  test('sessions older than six days are automatically discarded', () async {
    final expired = buildSession(
      startedAt: DateTime.now().subtract(const Duration(days: 7)),
    );
    SharedPreferences.setMockInitialValues({
      'active_competition_session': jsonEncode(expired.toJson()),
      'checkpoint_crossings_route_20': '[{"checkpointId":30}]',
    });

    final restored = await CompetitionSessionStore().loadActive();
    final preferences = await SharedPreferences.getInstance();

    expect(restored, isNull);
    expect(preferences.getString('active_competition_session'), isNull);
    expect(preferences.getString('checkpoint_crossings_route_20'), isNotNull);
  });
}
