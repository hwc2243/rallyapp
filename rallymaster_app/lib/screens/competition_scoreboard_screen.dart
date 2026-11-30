import 'dart:async';

import 'package:flutter/material.dart';

import '../models/app_session.dart';
import '../models/route_dto.dart';
import '../network/service_builder_http_client.dart';
import '../providers/external_api_client.dart';
import '../providers/route_provider.dart';
import '../providers/tenant_discriminator_provider.dart';

class CompetitionScoreboardScreen extends StatefulWidget {
  const CompetitionScoreboardScreen({
    super.key,
    required this.session,
    required this.route,
    required this.accessToken,
  });
  final AppSession session;
  final RouteDto route;
  final Future<String> Function() accessToken;
  @override
  State<CompetitionScoreboardScreen> createState() =>
      _CompetitionScoreboardScreenState();
}

class _CompetitionScoreboardScreenState
    extends State<CompetitionScoreboardScreen> {
  Map<String, dynamic>? _data;
  Timer? _timer;
  String? _error;
  @override
  void initState() {
    super.initState();
    _load();
    _timer = Timer.periodic(const Duration(seconds: 10), (_) => _load());
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  Future<void> _load() async {
    final id = widget.route.serverId;
    if (id == null) return;
    final tenant = TenantDiscriminatorProvider()
      ..setOrganizationId(widget.session.organizationId);
    final client = ServiceBuilderHttpClient(
      baseUrl: ExternalApiClient.defaultApiBaseUrl,
      headersProvider: () async => {
        'Authorization': 'Bearer ${await widget.accessToken()}',
      },
    );
    final provider = RouteProvider(httpClient: client, tenantProvider: tenant);
    try {
      final value = await provider.getCompetitionScoreboard(id);
      if (mounted)
        setState(() {
          _data = value;
          _error = null;
        });
    } catch (_) {
      if (mounted)
        setState(() => _error = 'Unable to load the live scoreboard.');
    } finally {
      provider.dispose();
      tenant.dispose();
      client.client.close();
    }
  }

  @override
  Widget build(BuildContext context) {
    final data = _data;
    return Scaffold(
      appBar: AppBar(
        title: const Text('Live scoreboard'),
        actions: [
          IconButton(onPressed: _load, icon: const Icon(Icons.refresh)),
        ],
      ),
      body: data == null
          ? Center(child: Text(_error ?? 'Loading…'))
          : _table(data),
    );
  }

  Widget _table(Map<String, dynamic> data) {
    final checkpoints = (data['checkpoints'] as List<dynamic>? ?? const []);
    final rows = (data['competitors'] as List<dynamic>? ?? const []);
    final finalResults = data['finalResults'] as bool? ?? false;
    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.all(12),
          child: Text(
            finalResults
                ? 'Final results'
                : 'Preliminary results — subject to RallyMaster review.',
          ),
        ),
        Expanded(
          child: SingleChildScrollView(
            scrollDirection: Axis.horizontal,
            child: SingleChildScrollView(
              child: DataTable(
                columns: [
                  const DataColumn(label: Text('CAR')),
                  ...checkpoints.map(
                    (value) => DataColumn(
                      label: Text(
                        'CP ${(value as Map<String, dynamic>)['checkpointNumber']}',
                      ),
                    ),
                  ),
                  const DataColumn(label: Text('TOTAL')),
                ],
                rows: rows.map((value) {
                  final row = value as Map<String, dynamic>;
                  final points = row['points'] as List<dynamic>? ?? const [];
                  return DataRow(
                    cells: [
                      DataCell(Text('${row['carNumber'] ?? '-'}')),
                      ...points.map(
                        (point) => DataCell(Text(point?.toString() ?? '-')),
                      ),
                      DataCell(Text('${row['totalPoints'] ?? 0}')),
                    ],
                  );
                }).toList(),
              ),
            ),
          ),
        ),
      ],
    );
  }
}
