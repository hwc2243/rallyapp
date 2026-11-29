import 'package:flutter_test/flutter_test.dart';
import 'package:rallymaster_compete/models/checkpoint_crossing.dart';
import 'package:rallymaster_compete/models/competition_checkpoint.dart';
import 'package:rallymaster_compete/models/competition_route_package.dart';
import 'package:rallymaster_compete/models/time_allowance.dart';
import 'package:rallymaster_compete/services/checkpoint_scoring_service.dart';

void main() {
  const service = CheckpointScoringService();
  final baseTime = DateTime.utc(2026, 1, 1, 12).millisecondsSinceEpoch;

  CompetitionRoutePackage routePackage({
    required String scoringUnit,
    required int maximumScore,
  }) => CompetitionRoutePackage(
    routeId: 1,
    rallyId: 1,
    timingPlanVersion: 1,
    carZeroStartEpochMillis: baseTime,
    timeZone: 'America/New_York',
    distanceUnit: 'MILES',
    scoringUnit: scoringUnit,
    carStartIntervalMillis: const Duration(minutes: 1).inMilliseconds,
    maximumCheckpointScore: maximumScore,
    acquisitionRadiusMeters: 150,
    checkpoints: [
      checkpoint(id: 10, position: 2, arrival: baseTime + 120000),
      checkpoint(id: 11, position: 5, arrival: baseTime + 300000),
    ],
  );

  test('uses car-number spacing and allowances only for future controls', () {
    final scores = service.calculate(
      routePackage: routePackage(scoringUnit: 'SECONDS', maximumScore: 100),
      carNumber: 5,
      crossings: [
        crossing(10, baseTime + 120000 + 300000 + 3900),
        crossing(11, baseTime + 300000 + 300000 + 30000 + 5100),
      ],
      allowances: const [
        TimeAllowance(millis: 30000, effectiveAfterRoutePosition: 2),
      ],
    );

    expect(scores[10]?.points, 3); // 5-minute car spacing, no future TA.
    expect(scores[11]?.points, 5); // Car spacing and the 30-second TA.
  });

  test('scores cents using floor and caps the checkpoint score', () {
    final scores = service.calculate(
      routePackage: routePackage(scoringUnit: 'CENTS', maximumScore: 4),
      carNumber: 0,
      crossings: [crossing(10, baseTime + 120000 + 3599)],
      allowances: const [],
    );

    expect(scores[10]?.points, 4); // floor(3.599 / .6) is 5, capped at 4.
  });

  test('resets time allowance at a restart for the next segment', () {
    final package = CompetitionRoutePackage(
      routeId: 1,
      rallyId: 1,
      timingPlanVersion: 1,
      carZeroStartEpochMillis: baseTime,
      timeZone: 'America/New_York',
      distanceUnit: 'MILES',
      scoringUnit: 'SECONDS',
      carStartIntervalMillis: 0,
      maximumCheckpointScore: 100,
      acquisitionRadiusMeters: 150,
      checkpoints: [
        checkpoint(id: 10, position: 2, arrival: baseTime + 120000),
        checkpoint(
          id: 20,
          position: 3,
          arrival: baseTime + 180000,
          type: 'RESTART',
        ),
        checkpoint(id: 30, position: 4, arrival: baseTime + 240000),
      ],
    );

    final scores = service.calculate(
      routePackage: package,
      carNumber: 0,
      crossings: [
        crossing(10, baseTime + 120000),
        crossing(30, baseTime + 240000),
      ],
      allowances: const [
        TimeAllowance(millis: 30000, effectiveAfterRoutePosition: 2),
      ],
    );

    expect(scores[10]?.points, 0);
    expect(scores[30]?.points, 0);
  });

  test('rounds the individual car segment start after restart spacing', () {
    // Car zero reaches the restart at 12:03:20. With one minute of restart
    // interval, car zero's next segment starts at 12:05:00. Car 1 has a
    // 30-second spacing, so its own start is ceil(12:03:20 + 1:00 + :30),
    // also 12:05:00—not 12:05:30.
    final package = CompetitionRoutePackage(
      routeId: 1,
      rallyId: 1,
      timingPlanVersion: 1,
      carZeroStartEpochMillis: baseTime,
      timeZone: 'America/New_York',
      distanceUnit: 'MILES',
      scoringUnit: 'SECONDS',
      carStartIntervalMillis: const Duration(seconds: 30).inMilliseconds,
      restartIntervalMillis: const Duration(minutes: 1).inMilliseconds,
      maximumCheckpointScore: 100,
      acquisitionRadiusMeters: 150,
      checkpoints: [
        checkpoint(
          id: 20,
          position: 3,
          arrival:
              baseTime + const Duration(minutes: 3, seconds: 20).inMilliseconds,
          type: 'RESTART',
        ),
        // Two minutes after car zero's 12:05:00 next-segment start.
        checkpoint(
          id: 30,
          position: 4,
          arrival: baseTime + const Duration(minutes: 7).inMilliseconds,
        ),
      ],
    );

    final scores = service.calculate(
      routePackage: package,
      carNumber: 1,
      crossings: [
        crossing(30, baseTime + const Duration(minutes: 7).inMilliseconds),
      ],
      allowances: const [],
    );

    expect(scores[30]?.points, 0);
  });
}

CompetitionCheckpoint checkpoint({
  required int id,
  required int position,
  required int arrival,
  String type = 'TIMED_CONTROL',
}) => CompetitionCheckpoint(
  id: id,
  number: id,
  routePosition: position,
  segmentNumber: 1,
  type: type,
  name: null,
  latitude: 40,
  longitude: -75,
  heading: null,
  distance: 1,
  notes: null,
  carZeroIdealArrivalEpochMillis: arrival,
);

CheckpointCrossing crossing(int checkpointId, int millis) => CheckpointCrossing(
  checkpointId: checkpointId,
  occurredAt: DateTime.fromMillisecondsSinceEpoch(millis, isUtc: true),
  closestDistanceMeters: 1,
  accuracyMeters: 1,
  heading: 90,
  speed: 10,
  interceptLatitude: 40,
  interceptLongitude: -75,
  samples: const [],
);
