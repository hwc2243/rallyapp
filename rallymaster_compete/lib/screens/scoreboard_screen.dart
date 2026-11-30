import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../models/discovered_rally.dart';
import '../services/competition_api_client.dart';
import '../services/competition_device_credential_store.dart';

class ScoreboardScreen extends StatefulWidget {
  const ScoreboardScreen({super.key, required this.rally, required this.route});
  final DiscoveredRally rally;
  final DiscoveredRoute route;
  @override
  State<ScoreboardScreen> createState() => _ScoreboardScreenState();
}

class _ScoreboardScreenState extends State<ScoreboardScreen> {
  final _api = CompetitionApiClient();
  Timer? _timer;
  CompetitionScoreboard? _scoreboard;
  String? _error;
  @override
  void initState() {
    super.initState();
    _load();
    _timer = Timer.periodic(const Duration(seconds: 30), (_) => _load());
  }

  @override
  void dispose() {
    _timer?.cancel();
    _api.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    try {
      final credential = await CompetitionDeviceCredentialStore.read();
      if (credential == null)
        throw StateError('No device credential is available.');
      final value = await _api.scoreboard(
        routeId: widget.route.id,
        credential: credential,
      );
      if (mounted)
        setState(() {
          _scoreboard = value;
          _error = null;
        });
    } on CompetitionApiException catch (error) {
      if (mounted) {
        setState(
          () => _error = error.statusCode == 401
              ? 'This device must be registered again before it can view the live scoreboard.'
              : 'Unable to load the live scoreboard (server error ${error.statusCode}).',
        );
      }
    } catch (error) {
      if (mounted) {
        setState(() => _error = 'Unable to load the live scoreboard: $error');
      }
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(
      title: const Text('Live scoreboard'),
      actions: [IconButton(onPressed: _load, icon: const Icon(Icons.refresh))],
    ),
    body: SafeArea(
      child: _error != null
          ? Center(child: Text(_error!))
          : _scoreboard == null
          ? const Center(child: CircularProgressIndicator())
          : _table(_scoreboard!),
    ),
  );
  Widget _table(CompetitionScoreboard board) => Column(
    children: [
      Padding(
        padding: const EdgeInsets.all(12),
        child: Text(
          board.finalResults
              ? 'Final results'
              : 'Preliminary results — subject to RallyMaster review.',
          style: Theme.of(context).textTheme.bodyMedium,
        ),
      ),
      Expanded(
        child: SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: SingleChildScrollView(
            child: DataTable(
              columns: [
                const DataColumn(label: Text('CAR')),
                ...board.checkpoints.map(
                  (value) => DataColumn(label: Text('CP $value')),
                ),
                const DataColumn(label: Text('TOTAL')),
              ],
              rows: board.competitors
                  .map(
                    (row) => DataRow(
                      cells: [
                        DataCell(Text('${row.carNumber ?? '-'}')),
                        ...row.points.map(
                          (value) => DataCell(Text(value?.toString() ?? '-')),
                        ),
                        DataCell(Text('${row.totalPoints}')),
                      ],
                    ),
                  )
                  .toList(),
            ),
          ),
        ),
      ),
    ],
  );
}
