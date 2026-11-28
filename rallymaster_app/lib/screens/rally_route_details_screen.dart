import 'package:flutter/material.dart';

import '../models/app_session.dart';
import '../models/rally_dto.dart';
import '../models/rally_settings.dart';
import '../models/route_dto.dart';
import '../network/service_builder_http_client.dart';
import '../providers/external_api_client.dart';
import '../providers/rally_provider.dart';
import '../providers/tenant_discriminator_provider.dart';

class RallyDetailsScreen extends StatefulWidget {
  const RallyDetailsScreen({
    super.key,
    required this.session,
    required this.rally,
    required this.accessToken,
  });
  final AppSession session;
  final RallyDto rally;
  final Future<String> Function() accessToken;
  @override
  State<RallyDetailsScreen> createState() => _RallyDetailsScreenState();
}

class _RallyDetailsScreenState extends State<RallyDetailsScreen> {
  RallySettings? _settings;
  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final id = widget.rally.serverId;
    if (id == null) return;
    final tenant = TenantDiscriminatorProvider()
      ..setOrganizationId(widget.session.organizationId);
    final client = ServiceBuilderHttpClient(
      baseUrl: ExternalApiClient.defaultApiBaseUrl,
      headersProvider: () async => {
        'Authorization': 'Bearer ${await widget.accessToken()}',
      },
    );
    final provider = RallyProvider(httpClient: client, tenantProvider: tenant);
    try {
      final value = await provider.getSettings(id);
      if (mounted) setState(() => _settings = value);
    } catch (_) {
    } finally {
      provider.dispose();
      tenant.dispose();
      client.client.close();
    }
  }

  String _duration(int? millis) {
    if (millis == null) return '—';
    final seconds = millis ~/ 1000;
    return '${seconds ~/ 60}:${(seconds % 60).toString().padLeft(2, '0')}';
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Rally details')),
    body: ListView(
      padding: const EdgeInsets.all(16),
      children: [
        _DetailsCard(
          children: [
            _DetailRow('Name', widget.rally.name ?? '—'),
            _DetailRow(
              'Description',
              widget.rally.description?.isNotEmpty == true
                  ? widget.rally.description!
                  : '—',
            ),
            _DetailRow('Date', widget.rally.date ?? '—'),
            const Divider(),
            const _SectionTitle('Rally defaults'),
            _DetailRow('Distance unit', _settings?.distanceUnit ?? '—'),
            _DetailRow('Scoring unit', _settings?.scoringUnit ?? '—'),
            _DetailRow(
              'Car start interval',
              _duration(_settings?.carStartIntervalMillis),
            ),
            _DetailRow(
              'Default rally speed',
              _settings?.defaultSpeed?.toString() ?? '—',
            ),
            _DetailRow(
              'Default restart interval',
              _duration(_settings?.defaultRestartIntervalMillis),
            ),
            _DetailRow(
              'Default pause',
              _duration(_settings?.defaultPauseDurationMillis),
            ),
          ],
        ),
      ],
    ),
  );
}

class RouteDetailsScreen extends StatelessWidget {
  const RouteDetailsScreen({
    super.key,
    required this.rally,
    required this.route,
  });
  final RallyDto rally;
  final RouteDto route;
  String _duration(int? millis) {
    if (millis == null) return '—';
    final seconds = millis ~/ 1000;
    return '${seconds ~/ 60}:${(seconds % 60).toString().padLeft(2, '0')}';
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Route details')),
    body: ListView(
      padding: const EdgeInsets.all(16),
      children: [
        _DetailsCard(
          children: [
            _DetailRow('Rally', rally.name ?? '—'),
            _DetailRow('Name', route.name ?? '—'),
            _DetailRow(
              'Description',
              route.description?.isNotEmpty == true ? route.description! : '—',
            ),
            _DetailRow('Status', route.status ?? '—'),
            _DetailRow('Time zone', route.timeZone ?? '—'),
            _DetailRow(
              'Car-zero start',
              route.carZeroStartEpochMillis == null
                  ? '—'
                  : DateTime.fromMillisecondsSinceEpoch(
                      route.carZeroStartEpochMillis!,
                    ).toString(),
            ),
            _DetailRow(
              'Maximum checkpoint score',
              route.maximumCheckpointScore?.toString() ?? '—',
            ),
            _DetailRow('Default speed', route.defaultSpeed?.toString() ?? '—'),
            _DetailRow(
              'Restart interval',
              _duration(route.restartIntervalMillis),
            ),
            _DetailRow(
              'Default pause',
              _duration(route.defaultPauseDurationMillis),
            ),
          ],
        ),
      ],
    ),
  );
}

class _DetailsCard extends StatelessWidget {
  const _DetailsCard({required this.children});
  final List<Widget> children;
  @override
  Widget build(BuildContext context) => Card(
    child: Padding(
      padding: const EdgeInsets.all(16),
      child: Column(children: children),
    ),
  );
}

class _DetailRow extends StatelessWidget {
  const _DetailRow(this.label, this.value);
  final String label;
  final String value;
  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.symmetric(vertical: 7),
    child: Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Expanded(
          child: Text(label, style: Theme.of(context).textTheme.labelLarge),
        ),
        const SizedBox(width: 16),
        Expanded(child: Text(value, textAlign: TextAlign.right)),
      ],
    ),
  );
}

class _SectionTitle extends StatelessWidget {
  const _SectionTitle(this.value);
  final String value;
  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.symmetric(vertical: 8),
    child: Align(
      alignment: Alignment.centerLeft,
      child: Text(value, style: Theme.of(context).textTheme.titleSmall),
    ),
  );
}
