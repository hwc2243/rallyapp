import 'package:flutter/material.dart';

import '../models/app_session.dart';
import '../models/competition_results_view.dart';
import '../models/route_dto.dart';
import '../network/service_builder_http_client.dart';
import '../providers/external_api_client.dart';
import '../providers/route_provider.dart';
import '../providers/tenant_discriminator_provider.dart';

/// Live results as recalculated and retained by the RallyMaster server.
class CompetitionResultsScreen extends StatefulWidget {
  const CompetitionResultsScreen({
    super.key,
    required this.session,
    required this.route,
    required this.accessToken,
  });

  final AppSession session;
  final RouteDto route;
  final Future<String> Function() accessToken;

  @override
  State<CompetitionResultsScreen> createState() =>
      _CompetitionResultsScreenState();
}

class _CompetitionResultsScreenState extends State<CompetitionResultsScreen> {
  CompetitionResultsView? _results;
  String? _error;
  var _loading = true;
  int _selectedCarIndex = 0;
  int? _selectedCheckpointId;
  final _checkpointKeys = <int, GlobalKey>{};

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final routeId = widget.route.serverId;
    if (routeId == null) {
      setState(() {
        _loading = false;
        _error = 'The selected route has no server id.';
      });
      return;
    }
    setState(() {
      _loading = true;
      _error = null;
    });
    final tenantProvider = TenantDiscriminatorProvider()
      ..setOrganizationId(widget.session.organizationId);
    final httpClient = ServiceBuilderHttpClient(
      baseUrl: ExternalApiClient.defaultApiBaseUrl,
      headersProvider: () async => {
        'Authorization': 'Bearer ${await widget.accessToken()}',
      },
    );
    final provider = RouteProvider(
      httpClient: httpClient,
      tenantProvider: tenantProvider,
    );
    try {
      final results = await provider.getCompetitionResults(routeId);
      if (mounted) {
        setState(() {
          _results = results;
          _selectedCarIndex = _selectedCarIndex.clamp(
            0,
            results.competitors.isEmpty ? 0 : results.competitors.length - 1,
          );
        });
      }
    } catch (error) {
      if (mounted) {
        setState(() => _error = 'Unable to load current results: $error');
      }
    } finally {
      provider.dispose();
      tenantProvider.dispose();
      httpClient.client.close();
      if (mounted) {
        setState(() => _loading = false);
      }
    }
  }

  Future<void> _resolve(
    CompetitionCheckpointResult result,
    String decision,
  ) async {
    final routeId = widget.route.serverId;
    final resultId = result.resultId;
    if (routeId == null || resultId == null) return;
    final reason = decision == 'EXCLUDE' ? await _reason() : null;
    if (!mounted ||
        (decision == 'EXCLUDE' && (reason == null || reason.isEmpty)))
      return;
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
      await provider.resolveCompetitionResult(
        routeId,
        resultId,
        decision: decision,
        reason: reason,
      );
      await _load();
    } finally {
      provider.dispose();
      tenant.dispose();
      client.client.close();
    }
  }

  Future<void> _manualOverride(CompetitionCheckpointResult result) async {
    final points = TextEditingController(
      text: result.serverPoints?.toString() ?? '0',
    );
    final reason = TextEditingController();
    var outcome = 'ON_TIME';
    final accepted = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setDialogState) => AlertDialog(
          title: const Text('Manual override'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(
                controller: points,
                keyboardType: TextInputType.number,
                decoration: const InputDecoration(labelText: 'Final points'),
              ),
              DropdownButtonFormField(
                value: outcome,
                items: const [
                  DropdownMenuItem(value: 'EARLY', child: Text('Early')),
                  DropdownMenuItem(value: 'LATE', child: Text('Late')),
                  DropdownMenuItem(value: 'ON_TIME', child: Text('On Time')),
                ],
                onChanged: (value) => setDialogState(() => outcome = value!),
                decoration: const InputDecoration(labelText: 'Result'),
              ),
              TextField(
                controller: reason,
                decoration: const InputDecoration(labelText: 'Reason'),
              ),
            ],
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context, false),
              child: const Text('Cancel'),
            ),
            FilledButton(
              onPressed: () => Navigator.pop(context, true),
              child: const Text('Save'),
            ),
          ],
        ),
      ),
    );
    if (accepted != true ||
        !mounted ||
        result.resultId == null ||
        widget.route.serverId == null)
      return;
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
      await provider.resolveCompetitionResult(
        widget.route.serverId!,
        result.resultId!,
        decision: 'MANUAL_OVERRIDE',
        manualPoints: int.tryParse(points.text),
        manualResult: outcome,
        reason: reason.text.trim(),
      );
      await _load();
    } finally {
      provider.dispose();
      tenant.dispose();
      client.client.close();
      points.dispose();
      reason.dispose();
    }
  }

  Future<String?> _reason() async {
    final controller = TextEditingController();
    final value = await showDialog<String>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Drop control for everyone'),
        content: TextField(
          controller: controller,
          autofocus: true,
          decoration: const InputDecoration(labelText: 'Reason'),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('Cancel'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(context, controller.text.trim()),
            child: const Text('Drop control'),
          ),
        ],
      ),
    );
    controller.dispose();
    return value;
  }

  Future<void> _clearResolution(CompetitionCheckpointResult result) async {
    if (result.resultId == null || widget.route.serverId == null) return;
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
      await provider.clearCompetitionResultResolution(
        widget.route.serverId!,
        result.resultId!,
      );
      await _load();
    } finally {
      provider.dispose();
      tenant.dispose();
      client.client.close();
    }
  }

  Future<void> _dropControl(CompetitionCheckpointResult result) async {
    final checkpointId = result.checkpointId;
    final routeId = widget.route.serverId;
    if (checkpointId == null || routeId == null) return;
    final reason = await _reason();
    if (!mounted || reason == null || reason.isEmpty) return;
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
      await provider.dropCompetitionCheckpoint(routeId, checkpointId, reason);
      await _load();
    } finally {
      provider.dispose();
      tenant.dispose();
      client.client.close();
    }
  }

  Future<void> _finalize() async {
    if (widget.route.serverId == null) return;
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Finalize results?'),
        content: const Text(
          'This completes the route and prevents further scoring changes.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text('Cancel'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(context, true),
            child: const Text('Finalize'),
          ),
        ],
      ),
    );
    if (confirmed != true || !mounted) return;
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
      await provider.finalizeCompetitionResults(widget.route.serverId!);
      if (mounted) Navigator.of(context).pop();
    } catch (_) {
      if (mounted)
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text(
              'Resolve all review-required controls before finalizing.',
            ),
          ),
        );
    } finally {
      provider.dispose();
      tenant.dispose();
      client.client.close();
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(
      title: const Text('Review results'),
      actions: [
        IconButton(
          onPressed:
              _results != null &&
                  _results!.competitors.every(
                    (value) => value.reviewRequiredCount == 0,
                  )
              ? _finalize
              : null,
          icon: const Icon(Icons.verified_outlined),
          tooltip: 'Finalize results',
        ),
        IconButton(
          onPressed: _loading ? null : _load,
          icon: const Icon(Icons.refresh),
          tooltip: 'Refresh',
        ),
      ],
    ),
    body: SafeArea(child: _body()),
  );

  Widget _body() {
    if (_loading) {
      return const Center(child: CircularProgressIndicator());
    }
    if (_error != null) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(_error!, textAlign: TextAlign.center),
              const SizedBox(height: 12),
              OutlinedButton.icon(
                onPressed: _load,
                icon: const Icon(Icons.refresh),
                label: const Text('Retry'),
              ),
            ],
          ),
        ),
      );
    }
    final competitors = [..._results!.competitors]
      ..sort(
        (left, right) =>
            (left.carNumber ?? 1 << 30).compareTo(right.carNumber ?? 1 << 30),
      );
    if (competitors.isEmpty) {
      return const Center(
        child: Text('No competitors have registered for this route.'),
      );
    }
    final selected =
        competitors[_selectedCarIndex.clamp(0, competitors.length - 1)];
    return RefreshIndicator(
      onRefresh: _load,
      child: LayoutBuilder(
        builder: (context, constraints) {
          final vertical = constraints.maxHeight > constraints.maxWidth;
          final scoreboard = _scoreboard(competitors);
          final detail = _detail(selected, competitors.length);
          return vertical
              ? Column(
                  children: [
                    Expanded(child: scoreboard),
                    const Divider(height: 1),
                    Expanded(child: detail),
                  ],
                )
              : Row(
                  children: [
                    Expanded(child: scoreboard),
                    const VerticalDivider(width: 1),
                    Expanded(flex: 2, child: detail),
                  ],
                );
        },
      ),
    );
  }

  Widget _scoreboard(List<CompetitionResultCompetitor> competitors) {
    final checkpoints = <int>{};
    for (final car in competitors) {
      for (final result in car.checkpointResults) {
        if (result.checkpointNumber != null)
          checkpoints.add(result.checkpointNumber!);
      }
    }
    final ordered = checkpoints.toList()..sort();
    return SingleChildScrollView(
      padding: const EdgeInsets.all(12),
      child: SingleChildScrollView(
        scrollDirection: Axis.horizontal,
        child: DataTable(
          columns: [
            const DataColumn(label: Text('CAR')),
            ...ordered.map((value) => DataColumn(label: Text('CP $value'))),
          ],
          rows: List.generate(competitors.length, (index) {
            final car = competitors[index];
            final byCheckpoint = {
              for (final result in car.checkpointResults)
                result.checkpointNumber: result,
            };
            return DataRow(
              selected: index == _selectedCarIndex,
              cells: [
                DataCell(
                  Text('Car ${car.carNumber ?? '—'}'),
                  onTap: () => setState(() => _selectedCarIndex = index),
                ),
                ...ordered.map((number) {
                  final result = byCheckpoint[number];
                  final matched = result?.status == 'MATCHED';
                  return DataCell(
                    Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 8,
                        vertical: 4,
                      ),
                      color: matched
                          ? Colors.green.withValues(alpha: .22)
                          : Colors.amber.withValues(alpha: .28),
                      child: Text(
                        result == null ||
                                result.checkpointType != 'TIMED_CONTROL'
                            ? '—'
                            : '${result.finalPoints ?? result.serverPoints ?? '—'}',
                      ),
                    ),
                    onTap: () {
                      setState(() {
                        _selectedCarIndex = index;
                        _selectedCheckpointId = result?.checkpointId;
                      });
                      WidgetsBinding.instance.addPostFrameCallback((_) {
                        final context = result?.checkpointId == null
                            ? null
                            : _checkpointKeys[result!.checkpointId]
                                  ?.currentContext;
                        if (context != null)
                          Scrollable.ensureVisible(
                            context,
                            duration: const Duration(milliseconds: 250),
                            alignment: .3,
                          );
                      });
                    },
                  );
                }),
              ],
            );
          }),
        ),
      ),
    );
  }

  Widget _detail(CompetitionResultCompetitor competitor, int count) => Column(
    children: [
      Padding(
        padding: const EdgeInsets.fromLTRB(12, 12, 12, 0),
        child: Row(
          children: [
            IconButton(
              onPressed: _selectedCarIndex > 0
                  ? () => setState(() => _selectedCarIndex--)
                  : null,
              icon: const Icon(Icons.arrow_back),
            ),
            Expanded(
              child: Text(
                'Car ${competitor.carNumber ?? '—'} · ${competitor.driverName} / ${competitor.navigatorName}',
                style: Theme.of(context).textTheme.titleMedium,
                textAlign: TextAlign.center,
              ),
            ),
            IconButton(
              onPressed: _selectedCarIndex < count - 1
                  ? () => setState(() => _selectedCarIndex++)
                  : null,
              icon: const Icon(Icons.arrow_forward),
            ),
          ],
        ),
      ),
      Expanded(
        child: ListView(
          padding: const EdgeInsets.all(12),
          children: [_competitorCard(competitor, expanded: true)],
        ),
      ),
    ],
  );

  Widget _competitorCard(
    CompetitionResultCompetitor competitor, {
    bool expanded = false,
  }) => Card(
    child: ExpansionTile(
      initiallyExpanded: expanded,
      title: Text(
        'Car ${competitor.carNumber ?? '—'} · ${competitor.driverName} / ${competitor.navigatorName}',
      ),
      subtitle: Text(
        '${competitor.completedTimedControls} controls · Official ${competitor.officialTotalScore} · Provisional ${competitor.provisionalTotalScore}${competitor.reviewRequiredCount == 0 ? '' : ' · ${competitor.reviewRequiredCount} review'}',
      ),
      children: [
        if (competitor.checkpointResults.isEmpty)
          const Padding(
            padding: EdgeInsets.all(16),
            child: Text('No timed controls completed yet.'),
          )
        else
          SingleChildScrollView(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.all(12),
            child: DataTable(
              columns: const [
                DataColumn(label: Text('Checkpoint')),
                DataColumn(label: Text('Type')),
                DataColumn(label: Text('Score')),
                DataColumn(label: Text('Status')),
                DataColumn(label: Text('Expected')),
                DataColumn(label: Text('Actual')),
                DataColumn(label: Text('Actions')),
              ],
              rows: competitor.checkpointResults
                  .map(
                    (result) => DataRow(
                      cells: [
                        DataCell(
                          Container(
                            key: result.checkpointId == null
                                ? null
                                : (_checkpointKeys[result.checkpointId!] ??=
                                      GlobalKey()),
                            child: Text(
                              'CP ${result.checkpointNumber?.toString() ?? '—'}',
                            ),
                          ),
                        ),
                        DataCell(
                          Text(
                            (result.checkpointType ?? '—').replaceAll('_', ' '),
                          ),
                        ),
                        DataCell(
                          Text(
                            result.checkpointType == 'TIMED_CONTROL'
                                ? (result.serverPoints?.toString() ?? '—')
                                : '—',
                          ),
                        ),
                        DataCell(
                          Text(
                            (result.resolutionDecision ?? result.status ?? '—')
                                .replaceAll('_', ' '),
                          ),
                        ),
                        DataCell(
                          Text(_time(result.expectedArrivalEpochMillis)),
                        ),
                        DataCell(Text(_time(result.actualArrivalEpochMillis))),
                        DataCell(
                          Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              if (result.resultId != null)
                                PopupMenuButton<String>(
                                  onSelected: (value) =>
                                      value == 'MANUAL_OVERRIDE'
                                      ? _manualOverride(result)
                                      : value == 'CLEAR'
                                      ? _clearResolution(result)
                                      : value == 'DROP'
                                      ? _dropControl(result)
                                      : _resolve(result, value),
                                  itemBuilder: (_) => [
                                    PopupMenuItem(
                                      value: 'ACCEPT_SERVER',
                                      child: Text('Accept server'),
                                    ),
                                    PopupMenuItem(
                                      value: 'ACCEPT_BACKUP',
                                      child: Text('Use backup evidence'),
                                    ),
                                    PopupMenuItem(
                                      value: 'DROP',
                                      child: Text('Drop control for everyone'),
                                    ),
                                    PopupMenuItem(
                                      value: 'MANUAL_OVERRIDE',
                                      child: Text('Manual override'),
                                    ),
                                    if (result.resolutionDecision != null)
                                      const PopupMenuItem(
                                        value: 'CLEAR',
                                        child: Text('Clear resolution'),
                                      ),
                                  ],
                                ),
                            ],
                          ),
                        ),
                      ],
                    ),
                  )
                  .toList(),
            ),
          ),
      ],
    ),
  );

  String _time(int? millis) {
    if (millis == null) return '—';
    final value = DateTime.fromMillisecondsSinceEpoch(millis).toLocal();
    return '${value.hour.toString().padLeft(2, '0')}:${value.minute.toString().padLeft(2, '0')}:${value.second.toString().padLeft(2, '0')}.${value.millisecond.toString().padLeft(3, '0')}';
  }
}
