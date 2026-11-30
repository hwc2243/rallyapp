import 'package:material_ui/material_ui.dart';

import 'models/competition_session.dart';
import 'screens/find_rally_screen.dart';
import 'screens/backup_pairing_screens.dart';
import 'screens/scoring_screen.dart';
import 'services/competition_session_store.dart';
import 'services/competition_api_client.dart';
import 'services/competition_device_identity.dart';
import 'services/competition_device_credential_store.dart';
import 'widgets/rallymaster_compete_about_dialog.dart';

void main() => runApp(const RallyMasterCompeteApp());

class RallyMasterCompeteApp extends StatelessWidget {
  const RallyMasterCompeteApp({super.key});

  @override
  Widget build(BuildContext context) => MaterialApp(
    title: 'RallyMaster Compete',
    debugShowCheckedModeBanner: false,
    theme: ThemeData(
      colorScheme: ColorScheme.fromSeed(seedColor: const Color(0xffff6b1a)),
      useMaterial3: true,
    ),
    home: const CompetitionSessionGate(),
  );
}

/// Resolves the saved in-progress route before showing normal event discovery.
/// The store discards only stale session pointers; score evidence remains local.
class CompetitionSessionGate extends StatefulWidget {
  const CompetitionSessionGate({super.key});

  @override
  State<CompetitionSessionGate> createState() => _CompetitionSessionGateState();
}

class _CompetitionSessionGateState extends State<CompetitionSessionGate> {
  final _sessionStore = CompetitionSessionStore();
  CompetitionSession? _session;
  var _loading = true;

  @override
  void initState() {
    super.initState();
    _loadSession();
  }

  Future<void> _loadSession() async {
    final session = await _sessionStore.loadActive();
    if (mounted) {
      setState(() {
        _session = session;
        _loading = false;
      });
    }
  }

  Future<void> _startNew() async {
    await _sessionStore.clear();
    if (mounted) setState(() => _session = null);
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) {
      return const Scaffold(body: Center(child: CircularProgressIndicator()));
    }
    final session = _session;
    if (session == null) return const CompeteHomeScreen();
    return _ResumeCompetitionScreen(session: session, onStartNew: _startNew);
  }
}

class _ResumeCompetitionScreen extends StatelessWidget {
  const _ResumeCompetitionScreen({
    required this.session,
    required this.onStartNew,
  });

  final CompetitionSession session;
  final Future<void> Function() onStartNew;

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Resume competition?')),
    body: SafeArea(
      child: Center(
        child: Padding(
          padding: const EdgeInsets.all(28),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Icon(
                Icons.flag_outlined,
                size: 64,
                color: Theme.of(context).colorScheme.primary,
              ),
              const SizedBox(height: 20),
              Text(
                'Continue your saved route?',
                style: Theme.of(context).textTheme.headlineSmall,
                textAlign: TextAlign.center,
              ),
              const SizedBox(height: 12),
              Text(
                '${session.rally.name}\n${session.route.name}\nCar ${session.carNumber}',
                style: Theme.of(context).textTheme.titleMedium,
                textAlign: TextAlign.center,
              ),
              const SizedBox(height: 28),
              FilledButton.icon(
                onPressed: () => Navigator.of(context).pushReplacement(
                  MaterialPageRoute<void>(
                    builder: (_) => ScoringScreen(
                      rally: session.rally,
                      route: session.route,
                      carNumber: session.carNumber,
                      entryId: session.entryId,
                      deviceRole: session.deviceRole,
                      initialSession: session,
                    ),
                  ),
                ),
                icon: const Icon(Icons.play_arrow),
                label: const Text('Continue route'),
              ),
              const SizedBox(height: 12),
              OutlinedButton.icon(
                onPressed: () async {
                  try {
                    final api = CompetitionApiClient();
                    final registration = await api.recoverCredential(
                      routeId: session.route.id,
                      deviceId: await CompetitionDeviceIdentity.getOrCreate(),
                    );
                    api.dispose();
                    if (registration?.deviceCredential == null)
                      throw StateError('Registration not found.');
                    await CompetitionDeviceCredentialStore.save(
                      registration!.deviceCredential!,
                    );
                    if (context.mounted) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(
                          content: Text(
                            'Device registration restored. You can continue the route.',
                          ),
                        ),
                      );
                    }
                  } catch (_) {
                    if (context.mounted)
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(
                          content: Text(
                            'Unable to restore this device registration.',
                          ),
                        ),
                      );
                  }
                },
                icon: const Icon(Icons.key_outlined),
                label: const Text('Reregister device'),
              ),
              const SizedBox(height: 12),
              OutlinedButton.icon(
                onPressed: onStartNew,
                icon: const Icon(Icons.add_road_outlined),
                label: const Text('Start new route'),
              ),
              const SizedBox(height: 12),
              Text(
                'Starting a new route keeps the saved telemetry and scoring evidence for later review.',
                style: Theme.of(context).textTheme.bodySmall,
                textAlign: TextAlign.center,
              ),
            ],
          ),
        ),
      ),
    ),
  );
}

class CompeteHomeScreen extends StatelessWidget {
  const CompeteHomeScreen({super.key});

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(
      title: const Text('RallyMaster Compete'),
      actions: [
        PopupMenuButton<_MenuAction>(
          tooltip: 'Menu',
          icon: const Icon(Icons.settings_outlined),
          onSelected: (action) {
            switch (action) {
              case _MenuAction.registerBackupDevice:
                Navigator.of(context).push<void>(
                  MaterialPageRoute<void>(
                    builder: (_) => const BackupPairingScanScreen(),
                  ),
                );
              case _MenuAction.about:
                showDialog<void>(
                  context: context,
                  builder: (_) => const RallyMasterCompeteAboutDialog(),
                );
            }
          },
          itemBuilder: (_) => const [
            PopupMenuItem(
              value: _MenuAction.registerBackupDevice,
              child: Text('Register backup device'),
            ),
            PopupMenuItem(value: _MenuAction.about, child: Text('About')),
          ],
        ),
      ],
    ),
    body: SafeArea(
      child: Center(
        child: Padding(
          padding: const EdgeInsets.all(32),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              const Image(
                image: AssetImage('assets/rallymaster_compete_about_logo.png'),
                width: 160,
                height: 160,
              ),
              const SizedBox(height: 24),
              Text(
                'RallyMaster Compete',
                style: Theme.of(context).textTheme.headlineMedium,
                textAlign: TextAlign.center,
              ),
              const SizedBox(height: 12),
              Text(
                'Competitor scoring for your next rally.',
                style: Theme.of(context).textTheme.titleMedium,
                textAlign: TextAlign.center,
              ),
              const SizedBox(height: 8),
              Text(
                'Find an active rally near you to get started.',
                style: Theme.of(context).textTheme.bodyMedium,
                textAlign: TextAlign.center,
              ),
              const SizedBox(height: 24),
              FilledButton.icon(
                onPressed: () => Navigator.of(context).push<void>(
                  MaterialPageRoute<void>(
                    builder: (_) => const FindRallyScreen(),
                  ),
                ),
                icon: const Icon(Icons.near_me_outlined),
                label: const Text('Find my rally'),
              ),
              const SizedBox(height: 12),
              OutlinedButton.icon(
                onPressed: () => Navigator.of(context).push<void>(
                  MaterialPageRoute<void>(
                    builder: (_) => const BackupPairingScanScreen(),
                  ),
                ),
                icon: const Icon(Icons.qr_code_scanner),
                label: const Text('Register as backup device'),
              ),
            ],
          ),
        ),
      ),
    ),
  );
}

enum _MenuAction { registerBackupDevice, about }
