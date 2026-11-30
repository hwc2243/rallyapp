import 'dart:convert';

import 'package:material_ui/material_ui.dart';
import 'package:mobile_scanner/mobile_scanner.dart';
import 'package:qr_flutter/qr_flutter.dart';

import '../models/discovered_rally.dart';
import '../services/competition_api_client.dart';
import '../services/competition_device_identity.dart';
import '../services/competition_device_credential_store.dart';
import 'route_confirmation_screen.dart';

/// Displays the one-time QR code a primary device uses to pair its backup.
class BackupPairingCodeScreen extends StatefulWidget {
  const BackupPairingCodeScreen({super.key, required this.entryId});

  final int entryId;

  @override
  State<BackupPairingCodeScreen> createState() =>
      _BackupPairingCodeScreenState();
}

class _BackupPairingCodeScreenState extends State<BackupPairingCodeScreen> {
  final _api = CompetitionApiClient();
  CompetitionBackupPairing? _pairing;
  var _replacing = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _create();
  }

  Future<void> _replaceBackupDevice() async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Replace backup device?'),
        content: const Text(
          'This disconnects the currently paired backup device. It will no longer be able to download this route or act as the team backup.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('Cancel'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('Replace'),
          ),
        ],
      ),
    );
    if (confirmed != true || !mounted) return;
    setState(() => _replacing = true);
    try {
      await _api.removeBackupDevice(
        entryId: widget.entryId,
        credential: await CompetitionDeviceCredentialStore.read() ?? '',
      );
      if (mounted) await _create();
    } on CompetitionApiException catch (error) {
      if (mounted) {
        setState(
          () => _error = error.statusCode == 401
              ? 'Only the primary device can replace the backup device.'
              : 'Unable to replace the backup device.',
        );
      }
    } catch (_) {
      if (mounted) {
        setState(() => _error = 'Unable to replace the backup device.');
      }
    } finally {
      if (mounted) setState(() => _replacing = false);
    }
  }

  @override
  void dispose() {
    _api.dispose();
    super.dispose();
  }

  Future<void> _create() async {
    setState(() {
      _pairing = null;
      _error = null;
    });
    try {
      final credential = await CompetitionDeviceCredentialStore.read();
      if (credential == null)
        throw StateError('This primary device must register again.');
      final pairing = await _api.createBackupPairing(
        entryId: widget.entryId,
        credential: credential,
      );
      if (mounted) setState(() => _pairing = pairing);
    } on CompetitionApiException catch (error) {
      if (mounted) {
        setState(
          () => _error = error.statusCode == 409
              ? 'A backup device is already paired to this team.'
              : 'Unable to create a backup pairing code.',
        );
      }
    } catch (_) {
      if (mounted) {
        setState(() => _error = 'Unable to create a backup pairing code.');
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final pairing = _pairing;
    return Scaffold(
      appBar: AppBar(title: const Text('Pair backup device')),
      body: SafeArea(
        child: Center(
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: pairing == null
                ? _error == null
                      ? const CircularProgressIndicator()
                      : Column(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Text(_error!, textAlign: TextAlign.center),
                            const SizedBox(height: 16),
                            FilledButton.icon(
                              onPressed: _create,
                              icon: const Icon(Icons.refresh),
                              label: const Text('Try again'),
                            ),
                            if (_error ==
                                'A backup device is already paired to this team.') ...[
                              const SizedBox(height: 12),
                              OutlinedButton.icon(
                                onPressed: _replacing
                                    ? null
                                    : _replaceBackupDevice,
                                icon: _replacing
                                    ? const SizedBox(
                                        width: 18,
                                        height: 18,
                                        child: CircularProgressIndicator(
                                          strokeWidth: 2,
                                        ),
                                      )
                                    : const Icon(Icons.swap_horiz),
                                label: Text(
                                  _replacing
                                      ? 'Replacing backup…'
                                      : 'Replace backup device',
                                ),
                              ),
                            ],
                          ],
                        )
                : Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text(
                        '${pairing.rallyName}\n${pairing.routeName}\nCar ${pairing.carNumber}',
                        textAlign: TextAlign.center,
                        style: Theme.of(context).textTheme.titleMedium,
                      ),
                      const SizedBox(height: 24),
                      QrImageView(
                        data: jsonEncode({
                          'type': 'rallymaster-backup-pairing',
                          'code': pairing.pairingCode,
                        }),
                        size: 260,
                        backgroundColor: Colors.white,
                      ),
                      const SizedBox(height: 20),
                      const Text(
                        'On the backup phone, select Register backup device and scan this code. '
                        'The backup scores locally and never submits official results.',
                        textAlign: TextAlign.center,
                      ),
                      const SizedBox(height: 12),
                      Text(
                        'This code expires in 10 minutes.',
                        style: Theme.of(context).textTheme.bodySmall,
                      ),
                    ],
                  ),
          ),
        ),
      ),
    );
  }
}

/// Scans and redeems the QR pairing code on the backup device.
class BackupPairingScanScreen extends StatefulWidget {
  const BackupPairingScanScreen({super.key});

  @override
  State<BackupPairingScanScreen> createState() =>
      _BackupPairingScanScreenState();
}

class _BackupPairingScanScreenState extends State<BackupPairingScanScreen> {
  final _api = CompetitionApiClient();
  var _redeeming = false;
  String? _error;

  @override
  void dispose() {
    _api.dispose();
    super.dispose();
  }

  Future<void> _onDetect(BarcodeCapture capture) async {
    if (_redeeming) return;
    final value = capture.barcodes.firstOrNull?.rawValue;
    if (value == null) return;
    final code = _pairingCode(value);
    if (code == null) {
      setState(() => _error = 'That is not a RallyMaster backup pairing code.');
      return;
    }
    setState(() {
      _redeeming = true;
      _error = null;
    });
    try {
      final pairing = await _api.redeemBackupPairing(
        pairingCode: code,
        deviceId: await CompetitionDeviceIdentity.getOrCreate(),
      );
      if (pairing.deviceCredential == null) {
        throw StateError('The server did not issue a backup credential.');
      }
      await CompetitionDeviceCredentialStore.save(pairing.deviceCredential!);
      if (!mounted) return;
      Navigator.of(context).pushReplacement(
        MaterialPageRoute<void>(
          builder: (_) => RouteConfirmationScreen(
            rally: DiscoveredRally(
              id: pairing.rallyId,
              name: pairing.rallyName,
              date: pairing.rallyDate,
            ),
            route: DiscoveredRoute(
              id: pairing.routeId,
              name: pairing.routeName,
            ),
            registration: CompetitionRegistration(
              entryId: pairing.entryId,
              carNumber: pairing.carNumber,
              deviceRole: 'BACKUP',
              driverFirstName: pairing.driverFirstName,
              driverLastName: pairing.driverLastName,
              navigatorFirstName: pairing.navigatorFirstName,
              navigatorLastName: pairing.navigatorLastName,
              rallyStartEpochMillis: pairing.rallyStartEpochMillis,
            ),
          ),
        ),
      );
    } on CompetitionApiException catch (error) {
      if (mounted) {
        setState(() {
          _redeeming = false;
          _error = error.statusCode == 409
              ? 'This pairing code is expired, used, or invalid.'
              : 'Unable to pair the backup device.';
        });
      }
    } catch (_) {
      if (mounted) {
        setState(() {
          _redeeming = false;
          _error = 'Unable to pair the backup device.';
        });
      }
    }
  }

  String? _pairingCode(String value) {
    try {
      final data = jsonDecode(value) as Map<String, dynamic>;
      return data['type'] == 'rallymaster-backup-pairing'
          ? data['code'] as String?
          : null;
    } catch (_) {
      return null;
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Register backup device')),
    body: Stack(
      fit: StackFit.expand,
      children: [
        MobileScanner(onDetect: _onDetect),
        Align(
          alignment: Alignment.bottomCenter,
          child: SafeArea(
            child: Container(
              width: double.infinity,
              color: Colors.black87,
              padding: const EdgeInsets.all(16),
              child: Text(
                _error ??
                    (_redeeming
                        ? 'Pairing backup device…'
                        : 'Scan the QR code shown on the primary device.'),
                textAlign: TextAlign.center,
                style: const TextStyle(color: Colors.white),
              ),
            ),
          ),
        ),
      ],
    ),
  );
}
