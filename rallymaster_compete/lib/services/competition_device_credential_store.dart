import 'package:flutter_secure_storage/flutter_secure_storage.dart';

class CompetitionDeviceCredentialStore {
  static const _key = 'competition_device_credential';
  static const _storage = FlutterSecureStorage();

  static Future<void> save(String credential) =>
      _storage.write(key: _key, value: credential);
  static Future<String?> read() => _storage.read(key: _key);
  static Future<void> clear() => _storage.delete(key: _key);
}
