import 'package:material_ui/material_ui.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../models/discovered_rally.dart';
import '../services/competition_api_client.dart';
import '../services/competition_device_identity.dart';
import 'backup_pairing_screens.dart';
import 'registration_screen.dart';
import 'scoring_screen.dart';

/// Final competitor check before locally starting checkpoint detection/scoring.
class RouteConfirmationScreen extends StatefulWidget {
  const RouteConfirmationScreen({
    super.key,
    required this.rally,
    required this.route,
    required this.registration,
  });

  final DiscoveredRally rally;
  final DiscoveredRoute route;
  final CompetitionRegistration registration;

  @override
  State<RouteConfirmationScreen> createState() =>
      _RouteConfirmationScreenState();
}

class _RouteConfirmationScreenState extends State<RouteConfirmationScreen> {
  static const _registrationKeys = [
    'competition_entry_id',
    'competition_rally_id',
    'competition_route_id',
    'competition_car_number',
  ];
  final _api = CompetitionApiClient();
  var _reregistering = false;
  String? _error;

  @override
  void dispose() {
    _api.dispose();
    super.dispose();
  }

  bool get _isBackup => widget.registration.deviceRole == 'BACKUP';

  Future<void> _reregister() async {
    if (_reregistering) return;
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Re-register team?'),
        content: const Text(
          'This removes the current team registration and lets you enter a new car number and team details. '
          'It is available only before checkpoint results have been submitted.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('Cancel'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('Re-register'),
          ),
        ],
      ),
    );
    if (confirmed != true || !mounted) return;
    setState(() {
      _reregistering = true;
      _error = null;
    });
    try {
      await _api.reregister(
        entryId: widget.registration.entryId,
        deviceId: await CompetitionDeviceIdentity.getOrCreate(),
      );
      final preferences = await SharedPreferences.getInstance();
      for (final key in _registrationKeys) {
        await preferences.remove(key);
      }
      if (!mounted) return;
      Navigator.of(context).pushReplacement(
        MaterialPageRoute<void>(
          builder: (_) =>
              RegistrationScreen(rally: widget.rally, route: widget.route),
        ),
      );
    } on CompetitionApiException catch (error) {
      if (mounted) {
        setState(
          () => _error = error.statusCode == 409
              ? 'This team has submitted checkpoint results and cannot be re-registered.'
              : 'Unable to clear the current registration.',
        );
      }
    } catch (_) {
      if (mounted) {
        setState(() => _error = 'Unable to clear the current registration.');
      }
    } finally {
      if (mounted) setState(() => _reregistering = false);
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(
      leading: const BackButton(),
      title: const Text('Confirm route'),
    ),
    body: SafeArea(
      child: ListView(
        padding: const EdgeInsets.all(24),
        children: [
          Text(
            'Confirm your competition details before beginning.',
            style: Theme.of(context).textTheme.titleMedium,
          ),
          const SizedBox(height: 20),
          _DetailRow(label: 'Rally', value: widget.rally.name),
          _DetailRow(label: 'Route', value: widget.route.name),
          _DetailRow(
            label: 'Car Number',
            value: widget.registration.carNumber.toString(),
          ),
          _DetailRow(
            label: 'Driver',
            value: _name(
              widget.registration.driverFirstName,
              widget.registration.driverLastName,
            ),
          ),
          _DetailRow(
            label: 'Navigator',
            value: _name(
              widget.registration.navigatorFirstName,
              widget.registration.navigatorLastName,
            ),
          ),
          _DetailRow(label: 'Rally Start', value: _rallyStart),
          if (_isBackup) ...[
            const SizedBox(height: 16),
            const Text(
              'BACKUP DEVICE — scoring is saved locally and is not submitted as an official result.',
              textAlign: TextAlign.center,
            ),
          ],
          if (_error != null) ...[
            const SizedBox(height: 16),
            Text(
              _error!,
              style: TextStyle(color: Theme.of(context).colorScheme.error),
            ),
          ],
          const SizedBox(height: 32),
          FilledButton.icon(
            onPressed: () => Navigator.of(context).pushReplacement(
              MaterialPageRoute<void>(
                builder: (_) => ScoringScreen(
                  rally: widget.rally,
                  route: widget.route,
                  carNumber: widget.registration.carNumber,
                  entryId: widget.registration.entryId,
                  deviceRole: widget.registration.deviceRole,
                ),
              ),
            ),
            icon: const Icon(Icons.play_arrow),
            label: const Text('Begin rally'),
          ),
          if (!_isBackup) ...[
            const SizedBox(height: 12),
            OutlinedButton.icon(
              onPressed: () => Navigator.of(context).push<void>(
                MaterialPageRoute<void>(
                  builder: (_) => BackupPairingCodeScreen(
                    entryId: widget.registration.entryId,
                  ),
                ),
              ),
              icon: const Icon(Icons.qr_code_2),
              label: const Text('Register backup device'),
            ),
            const SizedBox(height: 12),
            OutlinedButton.icon(
              onPressed: _reregistering ? null : _reregister,
              icon: _reregistering
                  ? const SizedBox(
                      width: 18,
                      height: 18,
                      child: CircularProgressIndicator(strokeWidth: 2),
                    )
                  : const Icon(Icons.edit_outlined),
              label: Text(
                _reregistering ? 'Clearing registration…' : 'Re-register',
              ),
            ),
          ],
        ],
      ),
    ),
  );

  String get _rallyStart {
    final millis = widget.registration.rallyStartEpochMillis;
    if (millis == null) return 'Not set';
    final time = DateTime.fromMillisecondsSinceEpoch(millis).toLocal();
    final hour = time.hour.toString().padLeft(2, '0');
    final minute = time.minute.toString().padLeft(2, '0');
    final second = time.second.toString().padLeft(2, '0');
    return '${time.month}/${time.day}/${time.year} $hour:$minute:$second';
  }

  String _name(String? first, String? last) {
    final value = [
      first,
      last,
    ].whereType<String>().where((part) => part.isNotEmpty).join(' ');
    return value.isEmpty ? 'Not available' : value;
  }
}

class _DetailRow extends StatelessWidget {
  const _DetailRow({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.symmetric(vertical: 8),
    child: Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        SizedBox(
          width: 115,
          child: Text(label, style: Theme.of(context).textTheme.labelLarge),
        ),
        Expanded(
          child: Text(value, style: Theme.of(context).textTheme.titleMedium),
        ),
      ],
    ),
  );
}
