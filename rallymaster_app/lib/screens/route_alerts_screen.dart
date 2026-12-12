import 'dart:convert';

import 'package:flutter/material.dart';

import '../models/app_session.dart';
import '../models/competitor_entry.dart';
import '../models/route_dto.dart';
import '../network/service_builder_http_client.dart';
import '../providers/external_api_client.dart';
import '../providers/route_provider.dart';
import '../providers/tenant_discriminator_provider.dart';

/// Sends and monitors operational alerts for the teams registered on one route.
class RouteAlertsScreen extends StatefulWidget {
  const RouteAlertsScreen({
    super.key,
    required this.session,
    required this.route,
    required this.accessToken,
  });
  final AppSession session;
  final RouteDto route;
  final Future<String> Function() accessToken;

  @override
  State<RouteAlertsScreen> createState() => _RouteAlertsScreenState();
}

class _RouteAlertsScreenState extends State<RouteAlertsScreen> {
  List<CompetitorEntry> _competitors = const [];
  List<_RouteAlert> _alerts = const [];
  bool _loading = true;
  bool _allRecipients = true;
  bool _sending = false;
  String _type = 'INFORMATION';
  String? _error;
  final _message = TextEditingController();
  final Set<int> _selectedEntries = <int>{};

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _message.dispose();
    super.dispose();
  }

  Future<List<CompetitorEntry>> _competitorsForRoute() async {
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
      return await provider.listCompetitors(widget.route.serverId!);
    } finally {
      provider.dispose();
      tenant.dispose();
      client.client.close();
    }
  }

  Future<void> _load() async {
    final routeId = widget.route.serverId;
    if (routeId == null) {
      setState(() {
        _loading = false;
        _error = 'The route is not saved on the server.';
      });
      return;
    }
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final api = ExternalApiClient.forSession(
        accessToken: widget.accessToken,
        session: widget.session,
      );
      final results = await Future.wait([
        _competitorsForRoute(),
        api.get('/api/external/route/$routeId/alerts'),
      ]);
      final response = results[1] as dynamic;
      final alerts = (jsonDecode(response.body) as List)
          .map((item) => _RouteAlert.fromJson(item as Map<String, dynamic>))
          .toList();
      if (mounted)
        setState(() {
          _competitors = results[0] as List<CompetitorEntry>;
          _alerts = alerts;
        });
    } catch (_) {
      if (mounted) setState(() => _error = 'Unable to load route alerts.');
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _send() async {
    final routeId = widget.route.serverId;
    if (routeId == null ||
        _message.text.trim().isEmpty ||
        (!_allRecipients && _selectedEntries.isEmpty))
      return;
    setState(() => _sending = true);
    try {
      final api = ExternalApiClient.forSession(
        accessToken: widget.accessToken,
        session: widget.session,
      );
      await api.post(
        '/api/external/route/$routeId/alerts',
        body: {
          'alertType': _type,
          'message': _message.text.trim(),
          'rallyEntryIds': _allRecipients ? <int>[] : _selectedEntries.toList(),
        },
      );
      _message.clear();
      setState(() {
        _allRecipients = true;
        _selectedEntries.clear();
      });
      await _load();
    } catch (_) {
      if (mounted)
        ScaffoldMessenger.of(
          context,
        ).showSnackBar(const SnackBar(content: Text('Unable to send alert.')));
    } finally {
      if (mounted) setState(() => _sending = false);
    }
  }

  Future<void> _cancel(_RouteAlert alert) async {
    final routeId = widget.route.serverId;
    if (routeId == null) return;
    try {
      final api = ExternalApiClient.forSession(
        accessToken: widget.accessToken,
        session: widget.session,
      );
      await api.delete('/api/external/route/$routeId/alerts/${alert.id}');
      await _load();
    } catch (_) {
      if (mounted)
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Unable to cancel alert.')),
        );
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(
      title: const Text('Route alerts'),
      actions: [
        IconButton(
          onPressed: _loading ? null : _load,
          icon: const Icon(Icons.refresh),
        ),
      ],
    ),
    body: _loading
        ? const Center(child: CircularProgressIndicator())
        : RefreshIndicator(
            onRefresh: _load,
            child: ListView(
              padding: const EdgeInsets.all(16),
              children: [
                _composer(),
                const SizedBox(height: 24),
                Text(
                  'Active and recent alerts',
                  style: Theme.of(context).textTheme.titleMedium,
                ),
                if (_error != null)
                  Padding(
                    padding: const EdgeInsets.only(top: 12),
                    child: Text(_error!),
                  ),
                if (_alerts.isEmpty)
                  const Padding(
                    padding: EdgeInsets.only(top: 12),
                    child: Text('No route alerts have been sent.'),
                  ),
                ..._alerts.map(_alertCard),
              ],
            ),
          ),
  );

  Widget _composer() => Card(
    child: Padding(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text('Send alert', style: Theme.of(context).textTheme.titleMedium),
          const SizedBox(height: 12),
          DropdownButtonFormField<String>(
            initialValue: _type,
            decoration: const InputDecoration(labelText: 'Alert type'),
            items: const [
              DropdownMenuItem(
                value: 'INFORMATION',
                child: Text('Information'),
              ),
              DropdownMenuItem(value: 'WARNING', child: Text('Warning')),
              DropdownMenuItem(value: 'EMERGENCY', child: Text('Emergency')),
            ],
            onChanged: (value) => setState(() => _type = value!),
          ),
          const SizedBox(height: 12),
          SegmentedButton<bool>(
            segments: const [
              ButtonSegment(value: true, label: Text('All')),
              ButtonSegment(value: false, label: Text('Selected cars')),
            ],
            selected: {_allRecipients},
            onSelectionChanged: (value) =>
                setState(() => _allRecipients = value.first),
          ),
          if (!_allRecipients) ...[
            const SizedBox(height: 8),
            ..._competitors.map(
              (entry) => CheckboxListTile(
                dense: true,
                contentPadding: EdgeInsets.zero,
                value: _selectedEntries.contains(entry.entryId),
                title: Text(
                  'Car ${entry.carNumber ?? '—'} · ${entry.driverName} / ${entry.navigatorName}',
                ),
                onChanged: (selected) => setState(() {
                  selected == true
                      ? _selectedEntries.add(entry.entryId)
                      : _selectedEntries.remove(entry.entryId);
                }),
              ),
            ),
          ],
          const SizedBox(height: 8),
          TextField(
            controller: _message,
            maxLength: 500,
            minLines: 2,
            maxLines: 4,
            decoration: const InputDecoration(labelText: 'Message'),
          ),
          const SizedBox(height: 8),
          Align(
            alignment: Alignment.centerRight,
            child: FilledButton.icon(
              onPressed: _sending ? null : _send,
              icon: const Icon(Icons.send),
              label: Text(_sending ? 'Sending…' : 'Send alert'),
            ),
          ),
        ],
      ),
    ),
  );

  Widget _alertCard(_RouteAlert alert) => Card(
    child: Padding(
      padding: const EdgeInsets.all(12),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Icon(
                alert.type == 'EMERGENCY'
                    ? Icons.warning_amber_rounded
                    : alert.type == 'WARNING'
                    ? Icons.warning
                    : Icons.info_outline,
                color: alert.type == 'EMERGENCY'
                    ? Colors.red
                    : alert.type == 'WARNING'
                    ? Colors.orange
                    : null,
              ),
              const SizedBox(width: 8),
              Expanded(child: Text(alert.message)),
              if (alert.status == 'ACTIVE')
                IconButton(
                  tooltip: 'Cancel alert',
                  icon: const Icon(Icons.cancel_outlined),
                  onPressed: () => _cancel(alert),
                )
              else
                Text(alert.status),
            ],
          ),
          Text(
            '${alert.type} · ${alert.acknowledgedCount}/${alert.recipientCount} acknowledged',
          ),
          const SizedBox(height: 6),
          Wrap(
            spacing: 6,
            runSpacing: 4,
            children: alert.recipients
                .map(
                  (recipient) => Chip(
                    label: Text(
                      'Car ${recipient.carNumber ?? '—'} · ${recipient.status}',
                    ),
                  ),
                )
                .toList(),
          ),
        ],
      ),
    ),
  );
}

class _RouteAlert {
  const _RouteAlert({
    required this.id,
    required this.type,
    required this.status,
    required this.message,
    required this.recipientCount,
    required this.acknowledgedCount,
    required this.recipients,
  });
  final int id, recipientCount, acknowledgedCount;
  final String type, status, message;
  final List<_AlertRecipient> recipients;
  factory _RouteAlert.fromJson(Map<String, dynamic> value) => _RouteAlert(
    id: (value['id'] as num).toInt(),
    type: value['alertType'] as String,
    status: value['status'] as String,
    message: value['message'] as String,
    recipientCount: (value['recipientCount'] as num).toInt(),
    acknowledgedCount: (value['acknowledgedCount'] as num).toInt(),
    recipients: (value['recipients'] as List? ?? const [])
        .map((item) => _AlertRecipient.fromJson(item as Map<String, dynamic>))
        .toList(),
  );
}

class _AlertRecipient {
  const _AlertRecipient(this.carNumber, this.status);
  final int? carNumber;
  final String status;
  factory _AlertRecipient.fromJson(Map<String, dynamic> value) =>
      _AlertRecipient(
        (value['carNumber'] as num?)?.toInt(),
        value['status'] as String? ?? 'PENDING',
      );
}
