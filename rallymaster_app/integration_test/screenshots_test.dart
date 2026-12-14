import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:geolocator/geolocator.dart';
import 'package:integration_test/integration_test.dart';
import 'package:rally_lib/rally_lib.dart';
import 'package:rallymaster_app/models/app_session.dart';
import 'package:rallymaster_app/models/checkpoint_dto.dart';
import 'package:rallymaster_app/models/competitor_entry.dart';
import 'package:rallymaster_app/models/organization_dto.dart';
import 'package:rallymaster_app/models/organization_membership_dto.dart';
import 'package:rallymaster_app/models/rally_dto.dart';
import 'package:rallymaster_app/models/route_dto.dart';
import 'package:rallymaster_app/models/route_instruction_dto.dart';
import 'package:rallymaster_app/models/route_item_display.dart';
import 'package:rallymaster_app/models/route_item_dto.dart';
import 'package:rallymaster_app/models/user_dto.dart';
import 'package:rallymaster_app/screens/competition_results_screen.dart';
import 'package:rallymaster_app/screens/competition_scoreboard_screen.dart';
import 'package:rallymaster_app/screens/competitor_telemetry_screen.dart';
import 'package:rallymaster_app/screens/competitors_screen.dart';
import 'package:rallymaster_app/screens/create_rally_screen.dart';
import 'package:rallymaster_app/screens/create_route_screen.dart';
import 'package:rallymaster_app/screens/plan_screen.dart';
import 'package:rallymaster_app/screens/route_actions_screen.dart';
import 'package:rallymaster_app/screens/route_view_screen.dart';
import 'package:rallymaster_app/screens/select_organization_screen.dart';
import 'package:rallymaster_app/screens/select_rally_screen.dart';
import 'package:rallymaster_app/screens/select_route_screen.dart';
import 'package:rallymaster_app/screens/settings_screen.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  final binding = IntegrationTestWidgetsFlutterBinding.ensureInitialized();
  WidgetsApp.debugAllowBannerOverride = false;

  late _MockBackendServer server;
  late HttpOverrides? previousHttpOverrides;
  late GeolocatorPlatform previousGeolocator;
  var surfaceConverted = false;

  setUpAll(() async {
    server = await _MockBackendServer.start();
    previousHttpOverrides = HttpOverrides.current;
    HttpOverrides.global = _LocalApiHttpOverrides(server.port);
    previousGeolocator = GeolocatorPlatform.instance;
    GeolocatorPlatform.instance = _MockGeolocatorPlatform();
  });

  tearDownAll(() async {
    GeolocatorPlatform.instance = previousGeolocator;
    HttpOverrides.global = previousHttpOverrides;
    await server.close();
  });

  Future<void> pumpFor(WidgetTester tester, Duration total) async {
    const step = Duration(milliseconds: 50);
    var elapsed = Duration.zero;
    while (elapsed < total) {
      await tester.pump(step);
      elapsed += step;
    }
  }

  Future<void> capture(WidgetTester tester, String name) async {
    await pumpFor(tester, const Duration(milliseconds: 300));
    if (Platform.isAndroid && !surfaceConverted) {
      await binding.convertFlutterSurfaceToImage();
      surfaceConverted = true;
      await pumpFor(tester, const Duration(milliseconds: 200));
    }
    await binding.takeScreenshot(name);
  }

  Future<void> mountScreen(
    WidgetTester tester,
    SharedPreferences prefs,
    Widget screen,
  ) async {
    await tester.pumpWidget(const SizedBox.shrink());
    await tester.pump(const Duration(milliseconds: 100));
    await tester.pumpWidget(
      ProviderScope(
        overrides: [sharedPreferencesProvider.overrideWithValue(prefs)],
        child: MaterialApp(
          title: 'RallyMaster',
          debugShowCheckedModeBanner: false,
          theme: ThemeData(
            colorScheme: ColorScheme.fromSeed(
              seedColor: const Color(0xffe56a24),
            ),
            useMaterial3: true,
          ),
          home: screen,
        ),
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 400));
  }

  Future<void> dismissKeyboard(WidgetTester tester) async {
    FocusManager.instance.primaryFocus?.unfocus();
    await pumpFor(tester, const Duration(milliseconds: 400));
  }

  Future<void> enterScrollableField(
    WidgetTester tester,
    Finder finder,
    String text,
  ) async {
    await tester.scrollUntilVisible(
      finder,
      150,
      scrollable: find.byType(Scrollable).first,
    );
    await pumpFor(tester, const Duration(milliseconds: 150));
    await tester.enterText(finder, text);
  }

  testWidgets('capture all user guide screenshots', (tester) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.clear();

    final fixtures = _SampleFixtures();

    // 1. Select organization
    await mountScreen(
      tester,
      prefs,
      SelectOrganizationScreen(
        user: fixtures.user,
        organizations: fixtures.organizations,
        accessToken: fixtures.accessToken,
      ),
    );
    await capture(tester, 'sign_in_and_select_org');

    // 2. Select rally
    await mountScreen(
      tester,
      prefs,
      SelectRallyScreen(
        session: fixtures.baseSession,
        accessToken: fixtures.accessToken,
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 400));
    await capture(tester, 'select_rally');

    // 3. Create rally
    await mountScreen(
      tester,
      prefs,
      CreateRallyScreen(
        session: fixtures.baseSession,
        accessToken: fixtures.accessToken,
      ),
    );
    await enterScrollableField(
      tester,
      find.widgetWithText(TextFormField, 'Rally name'),
      'Spring Blossom Tour',
    );
    await enterScrollableField(
      tester,
      find.widgetWithText(TextFormField, 'Description'),
      'Scenic morning TSD across Centre County backroads.',
    );
    await enterScrollableField(
      tester,
      find.widgetWithText(TextFormField, 'Default rally speed'),
      '36.0',
    );
    await enterScrollableField(
      tester,
      find.widgetWithText(TextFormField, 'Default restart interval'),
      '2:00',
    );
    await enterScrollableField(
      tester,
      find.widgetWithText(TextFormField, 'Default pause'),
      '0:30',
    );
    await tester.scrollUntilVisible(
      find.text('Rally defaults'),
      -150,
      scrollable: find.byType(Scrollable).first,
    );
    await dismissKeyboard(tester);
    await capture(tester, 'create_rally');

    // 4. Select route
    await mountScreen(
      tester,
      prefs,
      SelectRouteScreen(
        session: fixtures.baseSession,
        rally: fixtures.rally,
        accessToken: fixtures.accessToken,
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 400));
    await capture(tester, 'select_route');

    // 5. Create route
    await mountScreen(
      tester,
      prefs,
      CreateRouteScreen(
        session: fixtures.baseSession,
        rally: fixtures.rally,
        accessToken: fixtures.accessToken,
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 400));
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Route name'),
      'Morning Leg — Touring',
    );
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Description'),
      'Wooded ridge roads and covered bridges.',
    );
    await dismissKeyboard(tester);
    await capture(tester, 'create_route');

    // 6. Route actions (PLAN)
    await mountScreen(
      tester,
      prefs,
      RouteActionsScreen(
        session: fixtures.baseSession,
        rally: fixtures.rally,
        route: fixtures.planRoute,
        routeItems: fixtures.planRouteItems,
        accessToken: fixtures.accessToken,
      ),
    );
    await capture(tester, 'route_actions_plan');

    // 7. Set route start prompt
    await mountScreen(
      tester,
      prefs,
      PlanScreen(
        session: fixtures.emptyPlanSession,
        accessToken: fixtures.accessToken,
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 500));
    await capture(tester, 'recce_capture_start');
    await tester.tap(find.text('Cancel'));
    await pumpFor(tester, const Duration(milliseconds: 300));

    // 8. PrecisionDrive calibration overlay
    await prefs.remove('rallymasterPrecisionDriveCalibration');
    await mountScreen(
      tester,
      prefs,
      PlanScreen(
        session: fixtures.planSession(),
        accessToken: fixtures.accessToken,
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 1400));
    if (find.text('Use GPS-only calibration').evaluate().isNotEmpty) {
      await tester.tap(find.text('Use GPS-only calibration'));
      await pumpFor(tester, const Duration(milliseconds: 300));
    }
    await capture(tester, 'precision_drive_calibration');

    // 9. Plan screen split view (map + table + odometer)
    await prefs.setString(
      'rallymasterPrecisionDriveCalibration',
      jsonEncode(
        const PrecisionDriveCalibrationProfile(
          mountOrientation: PrecisionDriveMountOrientation.upright,
          gyroBiasX: 0.0,
          gyroBiasZ: 0.0,
          gravityX: 9.81,
        ).toJson(),
      ),
    );
    await prefs.setDouble('totalDistance', 12450.0);
    await prefs.setDouble('intervalDistance', 12450.0);
    await mountScreen(
      tester,
      prefs,
      PlanScreen(
        session: fixtures.planSession(),
        accessToken: fixtures.accessToken,
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 1800));
    await capture(tester, 'plan_screen_split');

    // 10. Rally odometer dialog
    await tester.tap(find.textContaining(' mi').first);
    await pumpFor(tester, const Duration(milliseconds: 400));
    await capture(tester, 'rally_odometer_dialog');
    await tester.tap(find.byTooltip('Close'));
    await pumpFor(tester, const Duration(milliseconds: 300));

    // 11. Add route item choice dialog
    await tester.tap(find.byTooltip('Add route item'));
    await pumpFor(tester, const Duration(milliseconds: 400));
    await capture(tester, 'recce_add_item_choice');

    // 12. Route instruction details dialog
    await tester.tap(
      find.descendant(
        of: find.byType(AlertDialog),
        matching: find.text('NRI'),
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 500));
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Instructions'),
      'Bear right at Y onto Pine Grove Rd',
    );
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Notes'),
      'Watch for gravel on exit',
    );
    await tester.ensureVisible(
      find.widgetWithText(TextFormField, 'Pause (mm:ss)'),
    );
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Pause (mm:ss)'),
      '0:30',
    );
    await dismissKeyboard(tester);
    await capture(tester, 'recce_nri_details');
    await tester.tap(
      find.descendant(
        of: find.byType(AlertDialog),
        matching: find.text('Cancel'),
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 300));

    // 13. Checkpoint details dialog
    await tester.tap(find.byTooltip('Add route item'));
    await pumpFor(tester, const Duration(milliseconds: 300));
    await tester.tap(
      find.descendant(
        of: find.byType(AlertDialog),
        matching: find.text('Checkpoint'),
      ),
    );
    for (var i = 0; i < 80; i++) {
      await tester.pump(const Duration(milliseconds: 100));
      if (find.text('Checkpoint details').evaluate().isNotEmpty) break;
    }
    await pumpFor(tester, const Duration(milliseconds: 300));
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Name'),
      'Control 3 — Pine Grove',
    );
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Notes'),
      'Marshal parked on right shoulder',
    );
    await dismissKeyboard(tester);
    await capture(tester, 'recce_checkpoint_details');
    await tester.tap(
      find.descendant(
        of: find.byType(AlertDialog),
        matching: find.text('Cancel'),
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 300));

    // 14. Route timing plan
    await mountScreen(
      tester,
      prefs,
      RouteViewScreen(
        session: fixtures.planSession(),
        items: fixtures.planRouteItems,
        accessToken: fixtures.accessToken,
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 400));
    await capture(tester, 'route_timing_plan');

    // 15. Publish route event password dialog
    await mountScreen(
      tester,
      prefs,
      RouteActionsScreen(
        session: fixtures.baseSession,
        rally: fixtures.rally,
        route: fixtures.planRoute,
        routeItems: fixtures.planRouteItems,
        accessToken: fixtures.accessToken,
      ),
    );
    await tester.tap(find.text('Publish'));
    await pumpFor(tester, const Duration(milliseconds: 400));
    await tester.enterText(
      find.widgetWithText(TextField, 'Event password'),
      'rally2026',
    );
    await dismissKeyboard(tester);
    await capture(tester, 'route_publish_password');
    await tester.tap(find.text('Cancel'));
    await pumpFor(tester, const Duration(milliseconds: 300));

    // 16. Route actions (ACTIVE)
    await mountScreen(
      tester,
      prefs,
      RouteActionsScreen(
        session: fixtures.baseSession,
        rally: fixtures.rally,
        route: fixtures.activeRoute,
        routeItems: fixtures.planRouteItems,
        accessToken: fixtures.accessToken,
      ),
    );
    await capture(tester, 'route_actions_active');

    // 17. Live scoreboard
    await mountScreen(
      tester,
      prefs,
      CompetitionScoreboardScreen(
        session: fixtures.baseSession,
        route: fixtures.activeRoute,
        accessToken: fixtures.accessToken,
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 500));
    await capture(tester, 'live_scoreboard');

    // 18. Competitors list
    await mountScreen(
      tester,
      prefs,
      CompetitorsScreen(
        session: fixtures.baseSession,
        route: fixtures.activeRoute,
        accessToken: fixtures.accessToken,
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 500));
    await capture(tester, 'competitors_list');

    // 19. Competitor telemetry
    await mountScreen(
      tester,
      prefs,
      CompetitorTelemetryScreen(
        session: fixtures.baseSession,
        route: fixtures.activeRoute,
        competitor: fixtures.sampleCompetitor,
        accessToken: fixtures.accessToken,
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 1800));
    await capture(tester, 'competitor_telemetry');

    // 20. Review results
    await mountScreen(
      tester,
      prefs,
      CompetitionResultsScreen(
        session: fixtures.baseSession,
        route: fixtures.activeRoute,
        accessToken: fixtures.accessToken,
      ),
    );
    await pumpFor(tester, const Duration(milliseconds: 500));
    await capture(tester, 'scoring_review_results');

    // 21. Manual override modal
    final actionMenus = find.descendant(
      of: find.byType(Card),
      matching: find.byIcon(Icons.more_vert),
    );
    await tester.ensureVisible(actionMenus.first);
    await pumpFor(tester, const Duration(milliseconds: 200));
    await tester.tap(actionMenus.first);
    await pumpFor(tester, const Duration(milliseconds: 400));
    await tester.tap(find.text('Manual override'));
    await pumpFor(tester, const Duration(milliseconds: 400));
    await tester.enterText(
      find.widgetWithText(TextField, 'Final points'),
      '4',
    );
    await tester.enterText(
      find.widgetWithText(TextField, 'Reason'),
      'Marshal backup log verified +4s late',
    );
    await dismissKeyboard(tester);
    await capture(tester, 'scoring_manual_override');
    await tester.tap(find.text('Cancel'));
    await pumpFor(tester, const Duration(milliseconds: 300));

    // 22. Settings screen
    await mountScreen(tester, prefs, const RallyMasterSettingsScreen());
    await capture(tester, 'settings_screen');
  });
}

class _SampleFixtures {
  Future<String> accessToken() async => 'screenshot-mock-token';

  final user = const UserDto(
    serverId: 1,
    emailAddress: 'rallymaster@appalachianrally.org',
    firstName: 'Alex',
    lastName: 'Morgan',
  );

  final organizations = const [
    OrganizationDto(serverId: 1, name: 'Appalachian Rally Club'),
    OrganizationDto(serverId: 2, name: 'Keystone TSD Organizers'),
  ];

  final membership = const OrganizationMembershipDto(
    serverId: 10,
    role: 'RALLY_MASTER',
    organizationId: 1,
    userId: 1,
  );

  final rally = const RallyDto(
    serverId: 100,
    name: 'Autumn Leaf TSD Rally',
    description: 'Scenic backroad brisk TSD through Centre County',
    date: '2026-10-17',
    organizationId: 1,
    userId: 1,
  );

  final planRoute = const RouteDto(
    serverId: 201,
    name: 'Morning Leg — Touring',
    description: 'Wooded ridge roads and covered bridges',
    status: 'PLAN',
    defaultSpeed: 36.0,
    restartIntervalMillis: 120000,
    defaultPauseDurationMillis: 30000,
    timeZone: 'America/New_York',
    carZeroStartEpochMillis: 1792238400000,
    maximumCheckpointScore: 100,
    organizationId: 1,
    rallyId: 100,
  );

  final activeRoute = const RouteDto(
    serverId: 202,
    name: 'Afternoon Leg — Brisk',
    description: 'Fast gravel & paved sweepers to finish',
    status: 'ACTIVE',
    defaultSpeed: 40.0,
    restartIntervalMillis: 120000,
    defaultPauseDurationMillis: 30000,
    timeZone: 'America/New_York',
    carZeroStartEpochMillis: 1792252800000,
    maximumCheckpointScore: 100,
    organizationId: 1,
    rallyId: 100,
  );

  AppSession get baseSession => AppSession(
    user: user,
    organization: organizations.first,
    organizationMembership: membership,
    rally: rally,
  );

  AppSession get emptyPlanSession => AppSession(
    user: user,
    organization: organizations.first,
    organizationMembership: membership,
    rally: rally,
    route: planRoute,
    routeItems: const [],
  );

  AppSession planSession() => AppSession(
    user: user,
    organization: organizations.first,
    organizationMembership: membership,
    rally: rally,
    route: planRoute,
    routeItems: planRouteItems,
  );

  late final List<RouteItemDisplay> planRouteItems = [
    _cp(
      id: 101,
      pos: 1,
      num: 1,
      type: 'START',
      name: 'Start — Boalsburg Square',
      dist: 0.000,
      lat: 40.7775,
      lon: -77.7918,
    ),
    _nri(
      id: 102,
      pos: 2,
      num: 1,
      text: 'Left at T onto Bear Meadows Rd',
      type: 'STANDARD',
      speedMode: 'RALLY_SPEED',
      dist: 0.450,
      lat: 40.7740,
      lon: -77.7852,
    ),
    _nri(
      id: 103,
      pos: 3,
      num: 2,
      text: 'Right at stop sign onto Laurel Run Rd',
      type: 'STANDARD',
      speedMode: 'INHERIT',
      pauseMillis: 30000,
      dist: 2.180,
      lat: 40.7685,
      lon: -77.7680,
    ),
    _cp(
      id: 104,
      pos: 4,
      num: 2,
      type: 'TIMED_CONTROL',
      name: 'Control 2 — Stone Bridge',
      dist: 4.620,
      lat: 40.7812,
      lon: -77.7520,
    ),
    _nri(
      id: 105,
      pos: 5,
      num: 3,
      text: 'Begin Transit to Lunch Stop',
      type: 'BEGIN_TRANSIT',
      speedMode: 'INHERIT',
      dist: 5.100,
      lat: 40.7890,
      lon: -77.7495,
    ),
    _nri(
      id: 106,
      pos: 6,
      num: 4,
      text: 'End Transit — Resume CAST 40',
      type: 'END_TRANSIT',
      speedMode: 'CUSTOM',
      speed: 40.0,
      transitMillis: 360000,
      dist: 7.736,
      lat: 40.7934,
      lon: -77.8600,
    ),
  ];

  RouteItemDisplay _cp({
    required int id,
    required int pos,
    required int num,
    required String type,
    required String name,
    required double dist,
    required double lat,
    required double lon,
  }) => RouteItemDisplay(
    item: RouteItemDto(
      serverId: id,
      itemType: 'CHECKPOINT',
      position: pos,
      latitude: lat,
      longitude: lon,
      heading: 45,
      distance: dist,
      organizationId: 1,
      routeId: 201,
    ),
    detail: name,
    checkpoint: CheckpointDto(
      serverId: id,
      itemType: 'CHECKPOINT',
      position: pos,
      latitude: lat,
      longitude: lon,
      heading: 45,
      distance: dist,
      organizationId: 1,
      routeId: 201,
      checkpointNumber: num,
      checkpointType: type,
      name: name,
    ),
  );

  RouteItemDisplay _nri({
    required int id,
    required int pos,
    required int num,
    required String text,
    required String type,
    required String speedMode,
    double? speed,
    int? pauseMillis,
    int? transitMillis,
    required double dist,
    required double lat,
    required double lon,
  }) => RouteItemDisplay(
    item: RouteItemDto(
      serverId: id,
      itemType: 'NRI',
      position: pos,
      latitude: lat,
      longitude: lon,
      heading: 90,
      distance: dist,
      organizationId: 1,
      routeId: 201,
    ),
    detail: text,
    routeInstruction: RouteInstructionDto(
      serverId: id,
      itemType: 'NRI',
      position: pos,
      latitude: lat,
      longitude: lon,
      heading: 90,
      distance: dist,
      organizationId: 1,
      routeId: 201,
      instructionNumber: num,
      instructionText: text,
      instructionType: type,
      speedMode: speedMode,
      speed: speed,
      pauseDurationMillis: pauseMillis,
      transitDurationMillis: transitMillis,
    ),
  );

  final sampleCompetitor = const CompetitorEntry(
    entryId: 1,
    carNumber: 1,
    driverFirstName: 'Jordan',
    driverLastName: 'Lee',
    navigatorFirstName: 'Sam',
    navigatorLastName: 'Patel',
    hasTelemetry: true,
  );
}

class _MockBackendServer {
  _MockBackendServer(this._server);

  final HttpServer _server;
  int get port => _server.port;

  static Future<_MockBackendServer> start() async {
    final server = await HttpServer.bind(InternetAddress.loopbackIPv4, 0);
    final mock = _MockBackendServer(server);
    server.listen(mock._handle);
    return mock;
  }

  Future<void> close() => _server.close(force: true);

  Future<void> _handle(HttpRequest request) async {
    final path = request.uri.path;
    Object? payload;
    int status = 200;

    if (path == '/api/external/rally') {
      payload = [
        {
          'id': 100,
          'name': 'Autumn Leaf TSD Rally',
          'description': 'Scenic backroad brisk TSD through Centre County',
          'date': '2026-10-17',
          'organizationId': 1,
          'userId': 1,
        },
        {
          'id': 101,
          'name': 'Frostbite Winter Challenge',
          'description': 'Snow-tire regularity run across Bald Eagle Ridge',
          'date': '2026-02-14',
          'organizationId': 1,
          'userId': 1,
        },
      ];
    } else if (RegExp(r'^/api/external/rally/\d+/settings$').hasMatch(path)) {
      payload = {
        'distanceUnit': 'MILES',
        'scoringUnit': 'SECONDS',
        'carStartIntervalMillis': 60000,
        'defaultSpeed': 36.0,
        'defaultRestartIntervalMillis': 120000,
        'defaultPauseDurationMillis': 30000,
      };
    } else if (RegExp(r'^/api/external/rally/\d+/routes$').hasMatch(path)) {
      payload = [
        {
          'id': 201,
          'name': 'Morning Leg — Touring',
          'description': 'Wooded ridge roads and covered bridges',
          'status': 'PLAN',
          'defaultSpeed': 36.0,
          'restartIntervalMillis': 120000,
          'defaultPauseDurationMillis': 30000,
          'timeZone': 'America/New_York',
          'carZeroStartEpochMillis': 1792238400000,
          'maximumCheckpointScore': 100,
          'organizationId': 1,
          'rallyId': 100,
        },
        {
          'id': 202,
          'name': 'Afternoon Leg — Brisk',
          'description': 'Fast gravel & paved sweepers to finish',
          'status': 'ACTIVE',
          'defaultSpeed': 40.0,
          'restartIntervalMillis': 120000,
          'defaultPauseDurationMillis': 30000,
          'timeZone': 'America/New_York',
          'carZeroStartEpochMillis': 1792252800000,
          'maximumCheckpointScore': 100,
          'organizationId': 1,
          'rallyId': 100,
        },
        {
          'id': 203,
          'name': 'Practice Loop',
          'description': 'Odometer check and warm-up loop',
          'status': 'COMPLETED',
          'defaultSpeed': 30.0,
          'timeZone': 'America/New_York',
          'carZeroStartEpochMillis': 1792231200000,
          'maximumCheckpointScore': 100,
          'organizationId': 1,
          'rallyId': 100,
        },
      ];
    } else if (RegExp(
      r'^/api/external/rally/\d+/publish-status$',
    ).hasMatch(path)) {
      payload = {'eventPasswordConfigured': false};
    } else if (RegExp(
      r'^/api/external/route/\d+/timing-plan$',
    ).hasMatch(path)) {
      payload = {
        'version': 2,
        'points': [
          {'routeItemId': 101, 'arrivalTime': '08:01:00', 'speed': null},
          {'routeItemId': 102, 'arrivalTime': '08:01:45', 'speed': 36.0},
          {'routeItemId': 103, 'arrivalTime': '08:04:38', 'speed': 36.0},
          {'routeItemId': 104, 'arrivalTime': '08:09:12', 'speed': 36.0},
          {'routeItemId': 105, 'arrivalTime': '08:10:00', 'speed': 36.0},
          {'routeItemId': 106, 'arrivalTime': '08:16:00', 'speed': 40.0},
        ],
      };
    } else if (RegExp(r'^/api/external/route/\d+/scoreboard$').hasMatch(path)) {
      payload = {
        'finalResults': false,
        'checkpoints': [
          {'checkpointNumber': 2},
          {'checkpointNumber': 3},
          {'checkpointNumber': 4},
          {'checkpointNumber': 5},
        ],
        'competitors': [
          {
            'carNumber': 1,
            'points': [2, 1, 4, 0],
            'totalPoints': 7,
          },
          {
            'carNumber': 2,
            'points': [5, 3, 2, 4],
            'totalPoints': 14,
          },
          {
            'carNumber': 3,
            'points': [0, 1, 2, 0],
            'totalPoints': 3,
          },
          {
            'carNumber': 4,
            'points': [8, 6, 3, 5],
            'totalPoints': 22,
          },
          {
            'carNumber': 5,
            'points': [3, 4, 2, null],
            'totalPoints': 9,
          },
        ],
      };
    } else if (RegExp(
      r'^/api/external/route/\d+/competitors$',
    ).hasMatch(path)) {
      payload = [
        {
          'entryId': 1,
          'carNumber': 1,
          'driverFirstName': 'Jordan',
          'driverLastName': 'Lee',
          'navigatorFirstName': 'Sam',
          'navigatorLastName': 'Patel',
          'hasTelemetry': true,
        },
        {
          'entryId': 2,
          'carNumber': 2,
          'driverFirstName': 'Casey',
          'driverLastName': 'Brooks',
          'navigatorFirstName': 'Riley',
          'navigatorLastName': 'Chen',
          'hasTelemetry': true,
        },
        {
          'entryId': 3,
          'carNumber': 3,
          'driverFirstName': 'Taylor',
          'driverLastName': 'Kim',
          'navigatorFirstName': 'Morgan',
          'navigatorLastName': 'Diaz',
          'hasTelemetry': true,
        },
        {
          'entryId': 4,
          'carNumber': 4,
          'driverFirstName': 'Drew',
          'driverLastName': 'Miller',
          'navigatorFirstName': 'Jamie',
          'navigatorLastName': 'Ross',
          'hasTelemetry': false,
        },
      ];
    } else if (RegExp(
      r'^/api/external/route/\d+/competitors/\d+/telemetry$',
    ).hasMatch(path)) {
      payload = {
        'entryId': 1,
        'carNumber': 1,
        'acquisitionRadiusMeters': 150.0,
        'checkpoints': [
          {
            'checkpointId': 101,
            'checkpointNumber': 1,
            'checkpointType': 'START',
            'checkpointName': 'Boalsburg Square',
            'latitude': 40.7775,
            'longitude': -77.7918,
            'heading': 45,
          },
          {
            'checkpointId': 104,
            'checkpointNumber': 2,
            'checkpointType': 'TIMED_CONTROL',
            'checkpointName': 'Stone Bridge',
            'latitude': 40.7812,
            'longitude': -77.7520,
            'heading': 60,
          },
          {
            'checkpointId': 107,
            'checkpointNumber': 3,
            'checkpointType': 'FINISH',
            'checkpointName': 'Tussey Ridge',
            'latitude': 40.7880,
            'longitude': -77.7410,
            'heading': 30,
          },
        ],
        'telemetry': [
          {
            'checkpointId': 101,
            'occurredAt': '2026-10-17T12:02:00Z',
            'interceptLatitude': 40.7775,
            'interceptLongitude': -77.7918,
            'samples': [
              {'latitude': 40.7768, 'longitude': -77.7929},
              {'latitude': 40.7772, 'longitude': -77.7923},
              {'latitude': 40.7775, 'longitude': -77.7918},
              {'latitude': 40.7779, 'longitude': -77.7910},
            ],
          },
          {
            'checkpointId': 104,
            'occurredAt': '2026-10-17T12:10:14.230Z',
            'interceptLatitude': 40.7812,
            'interceptLongitude': -77.7520,
            'samples': [
              {'latitude': 40.7804, 'longitude': -77.7536},
              {'latitude': 40.7808, 'longitude': -77.7528},
              {'latitude': 40.7812, 'longitude': -77.7520},
              {'latitude': 40.7816, 'longitude': -77.7511},
            ],
          },
        ],
      };
    } else if (RegExp(r'^/api/external/route/\d+/results$').hasMatch(path)) {
      payload = {
        'routeId': 202,
        'competitors': [
          {
            'entryId': 1,
            'carNumber': 1,
            'driverName': 'Jordan Lee',
            'navigatorName': 'Sam Patel',
            'provisionalTotalScore': 7,
            'officialTotalScore': 3,
            'completedTimedControls': 3,
            'reviewRequiredCount': 1,
            'checkpointResults': [
              {
                'checkpointId': 104,
                'checkpointNumber': 2,
                'checkpointType': 'TIMED_CONTROL',
                'clientActualArrivalEpochMillis': 1792253354200,
                'serverExpectedArrivalEpochMillis': 1792253352000,
                'serverPoints': 2,
                'status': 'MATCHED',
                'resultId': 501,
              },
              {
                'checkpointId': 108,
                'checkpointNumber': 3,
                'checkpointType': 'TIMED_CONTROL',
                'clientActualArrivalEpochMillis': 1792254011100,
                'serverExpectedArrivalEpochMillis': 1792254010000,
                'serverPoints': 1,
                'status': 'MATCHED',
                'resultId': 502,
              },
              {
                'checkpointId': 109,
                'checkpointNumber': 4,
                'checkpointType': 'TIMED_CONTROL',
                'clientActualArrivalEpochMillis': 1792254684000,
                'serverExpectedArrivalEpochMillis': 1792254680000,
                'serverPoints': 4,
                'status': 'REVIEW_REQUIRED',
                'resultId': 503,
              },
            ],
          },
          {
            'entryId': 2,
            'carNumber': 2,
            'driverName': 'Casey Brooks',
            'navigatorName': 'Riley Chen',
            'provisionalTotalScore': 10,
            'officialTotalScore': 10,
            'completedTimedControls': 3,
            'reviewRequiredCount': 0,
            'checkpointResults': [
              {
                'checkpointId': 104,
                'checkpointNumber': 2,
                'checkpointType': 'TIMED_CONTROL',
                'clientActualArrivalEpochMillis': 1792253417000,
                'serverExpectedArrivalEpochMillis': 1792253412000,
                'serverPoints': 5,
                'status': 'MATCHED',
                'resultId': 504,
              },
              {
                'checkpointId': 108,
                'checkpointNumber': 3,
                'checkpointType': 'TIMED_CONTROL',
                'clientActualArrivalEpochMillis': 1792254073000,
                'serverExpectedArrivalEpochMillis': 1792254070000,
                'serverPoints': 3,
                'status': 'MATCHED',
                'resultId': 505,
              },
              {
                'checkpointId': 109,
                'checkpointNumber': 4,
                'checkpointType': 'TIMED_CONTROL',
                'clientActualArrivalEpochMillis': 1792254742000,
                'serverExpectedArrivalEpochMillis': 1792254740000,
                'serverPoints': 2,
                'status': 'MATCHED',
                'resultId': 506,
              },
            ],
          },
          {
            'entryId': 3,
            'carNumber': 3,
            'driverName': 'Taylor Kim',
            'navigatorName': 'Morgan Diaz',
            'provisionalTotalScore': 3,
            'officialTotalScore': 1,
            'completedTimedControls': 3,
            'reviewRequiredCount': 1,
            'checkpointResults': [
              {
                'checkpointId': 104,
                'checkpointNumber': 2,
                'checkpointType': 'TIMED_CONTROL',
                'clientActualArrivalEpochMillis': 1792253472000,
                'serverExpectedArrivalEpochMillis': 1792253472000,
                'serverPoints': 0,
                'status': 'MATCHED',
                'resultId': 507,
              },
              {
                'checkpointId': 108,
                'checkpointNumber': 3,
                'checkpointType': 'TIMED_CONTROL',
                'clientActualArrivalEpochMillis': 1792254131000,
                'serverExpectedArrivalEpochMillis': 1792254130000,
                'serverPoints': 1,
                'status': 'MATCHED',
                'resultId': 508,
              },
              {
                'checkpointId': 109,
                'checkpointNumber': 4,
                'checkpointType': 'TIMED_CONTROL',
                'clientActualArrivalEpochMillis': 1792254802000,
                'serverExpectedArrivalEpochMillis': 1792254800000,
                'serverPoints': 2,
                'status': 'REVIEW_REQUIRED',
                'resultId': 509,
              },
            ],
          },
        ],
      };
    } else {
      status = 404;
      payload = {'error': 'Not mocked: $path'};
    }

    request.response.statusCode = status;
    request.response.headers.contentType = ContentType.json;
    request.response.write(jsonEncode(payload));
    await request.response.close();
  }
}

class _LocalApiHttpOverrides extends HttpOverrides {
  _LocalApiHttpOverrides(this.localPort);

  final int localPort;

  @override
  HttpClient createHttpClient(SecurityContext? context) =>
      _InterceptingHttpClient(super.createHttpClient(context), localPort);
}

class _InterceptingHttpClient implements HttpClient {
  _InterceptingHttpClient(this._inner, this._localPort);

  final HttpClient _inner;
  final int _localPort;

  Uri _rewrite(Uri uri) {
    if (uri.host == 'rallymaster.tigercraftsoftware.com') {
      return uri.replace(scheme: 'http', host: '127.0.0.1', port: _localPort);
    }
    return uri;
  }

  @override
  Future<HttpClientRequest> openUrl(String method, Uri url) =>
      _inner.openUrl(method, _rewrite(url));

  @override
  Future<HttpClientRequest> open(
    String method,
    String host,
    int port,
    String path,
  ) {
    if (host == 'rallymaster.tigercraftsoftware.com') {
      return _inner.open(method, '127.0.0.1', _localPort, path);
    }
    return _inner.open(method, host, port, path);
  }

  @override
  Future<HttpClientRequest> get(String host, int port, String path) =>
      open('GET', host, port, path);

  @override
  Future<HttpClientRequest> getUrl(Uri url) => openUrl('GET', url);

  @override
  Future<HttpClientRequest> post(String host, int port, String path) =>
      open('POST', host, port, path);

  @override
  Future<HttpClientRequest> postUrl(Uri url) => openUrl('POST', url);

  @override
  Future<HttpClientRequest> put(String host, int port, String path) =>
      open('PUT', host, port, path);

  @override
  Future<HttpClientRequest> putUrl(Uri url) => openUrl('PUT', url);

  @override
  Future<HttpClientRequest> delete(String host, int port, String path) =>
      open('DELETE', host, port, path);

  @override
  Future<HttpClientRequest> deleteUrl(Uri url) => openUrl('DELETE', url);

  @override
  Future<HttpClientRequest> head(String host, int port, String path) =>
      open('HEAD', host, port, path);

  @override
  Future<HttpClientRequest> headUrl(Uri url) => openUrl('HEAD', url);

  @override
  Future<HttpClientRequest> patch(String host, int port, String path) =>
      open('PATCH', host, port, path);

  @override
  Future<HttpClientRequest> patchUrl(Uri url) => openUrl('PATCH', url);

  @override
  bool get autoUncompress => _inner.autoUncompress;
  @override
  set autoUncompress(bool value) => _inner.autoUncompress = value;

  @override
  Duration? get connectionTimeout => _inner.connectionTimeout;
  @override
  set connectionTimeout(Duration? value) => _inner.connectionTimeout = value;

  @override
  Duration get idleTimeout => _inner.idleTimeout;
  @override
  set idleTimeout(Duration value) => _inner.idleTimeout = value;

  @override
  int? get maxConnectionsPerHost => _inner.maxConnectionsPerHost;
  @override
  set maxConnectionsPerHost(int? value) =>
      _inner.maxConnectionsPerHost = value;

  @override
  String? get userAgent => _inner.userAgent;
  @override
  set userAgent(String? value) => _inner.userAgent = value;

  @override
  void addCredentials(
    Uri url,
    String realm,
    HttpClientCredentials credentials,
  ) => _inner.addCredentials(url, realm, credentials);

  @override
  void addProxyCredentials(
    String host,
    int port,
    String realm,
    HttpClientCredentials credentials,
  ) => _inner.addProxyCredentials(host, port, realm, credentials);

  @override
  set authenticate(
    Future<bool> Function(Uri url, String scheme, String? realm)? f,
  ) => _inner.authenticate = f;

  @override
  set authenticateProxy(
    Future<bool> Function(String host, int port, String scheme, String? realm)?
    f,
  ) => _inner.authenticateProxy = f;

  @override
  set badCertificateCallback(
    bool Function(X509Certificate cert, String host, int port)? callback,
  ) => _inner.badCertificateCallback = callback;

  @override
  void close({bool force = false}) => _inner.close(force: force);

  @override
  set connectionFactory(
    Future<ConnectionTask<Socket>> Function(
      Uri url,
      String? proxyHost,
      int? proxyPort,
    )?
    f,
  ) => _inner.connectionFactory = f;

  @override
  set findProxy(String Function(Uri url)? f) => _inner.findProxy = f;

  @override
  set keyLog(Function(String line)? callback) => _inner.keyLog = callback;
}

class _MockGeolocatorPlatform extends GeolocatorPlatform {
  Position _sample() => Position(
    latitude: 40.7934,
    longitude: -77.8600,
    timestamp: DateTime.now(),
    accuracy: 4.2,
    altitude: 350.0,
    altitudeAccuracy: 3.0,
    heading: 45.0,
    headingAccuracy: 2.0,
    speed: 0.0,
    speedAccuracy: 0.5,
  );

  @override
  Future<LocationPermission> checkPermission() async =>
      LocationPermission.whileInUse;

  @override
  Future<LocationPermission> requestPermission() async =>
      LocationPermission.whileInUse;

  @override
  Future<bool> isLocationServiceEnabled() async => true;

  @override
  Future<Position?> getLastKnownPosition({
    bool forceLocationManager = false,
  }) async => _sample();

  @override
  Future<Position> getCurrentPosition({
    LocationSettings? locationSettings,
  }) async => _sample();

  @override
  Stream<Position> getPositionStream({LocationSettings? locationSettings}) =>
      Stream<Position>.periodic(const Duration(seconds: 2), (_) => _sample());

  @override
  Future<LocationAccuracyStatus> getLocationAccuracy() async =>
      LocationAccuracyStatus.precise;
}
