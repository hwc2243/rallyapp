import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:rallymaster_compete/services/competition_api_client.dart';

void main() {
  test('decodes the public rally discovery response', () async {
    final client = MockClient((request) async {
      expect(request.url.path, '/api/compete/events/discover');
      expect(request.url.queryParameters['latitude'], '40.0');
      expect(request.url.queryParameters['longitude'], '-75.0');
      return http.Response(
        '[{"rallyId":7,"name":"Fall Rally","date":"2026-11-06"}]',
        200,
      );
    });
    final api = CompetitionApiClient(client: client);

    final rallies = await api.discover(latitude: 40, longitude: -75);

    expect(rallies, hasLength(1));
    expect(rallies.single.id, 7);
    api.dispose();
  });

  test('loads active routes only after a rally is selected', () async {
    final client = MockClient((request) async {
      expect(request.url.path, '/api/compete/events/7/routes');
      return http.Response('[{"routeId":12,"name":"Main Route"}]', 200);
    });
    final api = CompetitionApiClient(client: client);

    final routes = await api.activeRoutes(7);

    expect(routes.single.id, 12);
    expect(routes.single.name, 'Main Route');
    api.dispose();
  });

  test('authenticates then registers a selected team', () async {
    final client = MockClient((request) async {
      if (request.url.path == '/api/compete/authenticate') {
        expect(request.method, 'POST');
        expect(request.body, contains('event-password'));
        return http.Response('{"registrationToken":"token-123"}', 200);
      }
      expect(request.url.path, '/api/compete/registrations');
      expect(request.method, 'POST');
      expect(request.body, contains('"routeId":12'));
      expect(request.body, contains('"registrationToken":"token-123"'));
      return http.Response('{"entryId":55,"carNumber":9}', 201);
    });
    final api = CompetitionApiClient(client: client);

    final authentication = await api.authenticate(
      rallyId: 7,
      password: 'event-password',
    );
    final registration = await api.register(
      rallyId: 7,
      routeId: 12,
      registrationToken: authentication.registrationToken,
      driverFirstName: 'Driver',
      driverLastName: 'One',
      navigatorFirstName: 'Navigator',
      navigatorLastName: 'One',
      carNumber: 9,
      deviceId: 'device-1',
    );

    expect(registration.entryId, 55);
    expect(registration.carNumber, 9);
    api.dispose();
  });

  test(
    'downloads the configured route package for the registered device',
    () async {
      final client = MockClient((request) async {
        expect(request.url.path, '/api/compete/routes/12/package');
        expect(request.headers['authorization'], 'Bearer credential-1');
        return http.Response(
          '{"routeId":12,"rallyId":7,"timingPlanVersion":3,'
          '"checkpointAcquisitionRadiusMeters":175.0,"checkpoints":['
          '{"checkpointId":31,"checkpointNumber":2,"checkpointType":"TIMED_CONTROL",'
          '"name":"Control 2","latitude":40.1,"longitude":-75.2,'
          '"heading":90,"distance":1.5,"notes":"Test",'
          '"carZeroIdealArrivalEpochMillis":123456789}]}',
          200,
        );
      });
      final api = CompetitionApiClient(client: client);

      final routePackage = await api.downloadRoutePackage(
        routeId: 12,
        credential: 'credential-1',
      );

      expect(routePackage.acquisitionRadiusMeters, 175.0);
      expect(routePackage.checkpoints.single.number, 2);
      expect(routePackage.checkpoints.single.type, 'TIMED_CONTROL');
      api.dispose();
    },
  );

  test('finds an existing registration for the primary device', () async {
    final client = MockClient((request) async {
      expect(request.url.path, '/api/compete/registrations/routes/12');
      expect(request.headers['x-competition-device-id'], 'device-1');
      return http.Response(
        '{"entryId":55,"rallyId":7,"routeId":12,"carNumber":9}',
        200,
      );
    });
    final api = CompetitionApiClient(client: client);

    final registration = await api.existingRegistration(
      routeId: 12,
      deviceId: 'device-1',
    );

    expect(registration?.entryId, 55);
    expect(registration?.carNumber, 9);
    api.dispose();
  });

  test('loads a prior route registration as new-route form defaults', () async {
    final client = MockClient((request) async {
      expect(
        request.url.path,
        '/api/compete/registrations/rallies/7/most-recent',
      );
      expect(request.headers['x-competition-device-id'], 'device-1');
      return http.Response(
        '{"entryId":54,"rallyId":7,"routeId":11,"carNumber":9,'
        '"driverFirstName":"Driver","driverLastName":"One",'
        '"navigatorFirstName":"Navigator","navigatorLastName":"One"}',
        200,
      );
    });
    final api = CompetitionApiClient(client: client);

    final registration = await api.mostRecentRallyRegistration(
      rallyId: 7,
      deviceId: 'device-1',
    );

    expect(registration?.entryId, 54);
    expect(registration?.carNumber, 9);
    expect(registration?.driverFirstName, 'Driver');
    api.dispose();
  });

  test('creates then redeems a one-time backup device pairing', () async {
    var createCalled = false;
    final client = MockClient((request) async {
      if (request.url.path == '/api/compete/registrations/55/backup-pairing') {
        createCalled = true;
        expect(request.method, 'POST');
        expect(request.headers['authorization'], 'Bearer primary-credential');
        return http.Response(
          '{"entryId":55,"rallyId":7,"rallyName":"Fall Rally",'
          '"rallyDate":"2026-11-06","routeId":12,"routeName":"Main Route",'
          '"carNumber":9,"pairingCode":"one-time-code",'
          '"expiresAtEpochMillis":1794000000000}',
          200,
        );
      }
      expect(
        request.url.path,
        '/api/compete/registrations/backup-pairings/redeem',
      );
      expect(request.method, 'POST');
      expect(request.body, contains('one-time-code'));
      expect(request.body, contains('backup-device'));
      return http.Response(
        '{"entryId":55,"rallyId":7,"rallyName":"Fall Rally",'
        '"rallyDate":"2026-11-06","routeId":12,"routeName":"Main Route",'
        '"carNumber":9}',
        200,
      );
    });
    final api = CompetitionApiClient(client: client);

    final created = await api.createBackupPairing(
      entryId: 55,
      credential: 'primary-credential',
    );
    final redeemed = await api.redeemBackupPairing(
      pairingCode: created.pairingCode!,
      deviceId: 'backup-device',
    );

    expect(createCalled, isTrue);
    expect(redeemed.routeName, 'Main Route');
    expect(redeemed.carNumber, 9);
    api.dispose();
  });
}
