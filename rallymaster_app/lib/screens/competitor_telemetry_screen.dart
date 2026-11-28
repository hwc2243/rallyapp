import 'package:flutter/material.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';

import '../models/app_session.dart';
import '../models/competitor_entry.dart';
import '../models/competitor_telemetry_view.dart';
import '../models/route_dto.dart';
import '../network/service_builder_http_client.dart';
import '../providers/external_api_client.dart';
import '../providers/route_provider.dart';
import '../providers/tenant_discriminator_provider.dart';

/// Displays all uploaded diagnostic telemetry for a team and its route checkpoints.
class CompetitorTelemetryScreen extends StatefulWidget {
  const CompetitorTelemetryScreen({
    super.key,
    required this.session,
    required this.route,
    required this.competitor,
    required this.accessToken,
  });
  final AppSession session;
  final RouteDto route;
  final CompetitorEntry competitor;
  final Future<String> Function() accessToken;
  @override
  State<CompetitorTelemetryScreen> createState() =>
      _CompetitorTelemetryScreenState();
}

class _CompetitorTelemetryScreenState extends State<CompetitorTelemetryScreen> {
  final _mapController = MapController();
  final _tableController = ScrollController();
  CompetitorTelemetryView? _view;
  int? _selectedCheckpointId;
  String? _error;

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _tableController.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    final routeId = widget.route.serverId;
    if (routeId == null) return;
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
      final view = await provider.getCompetitorTelemetry(
        routeId,
        widget.competitor.entryId,
      );
      if (mounted) {
        setState(() => _view = view);
        final firstMappable = view.checkpoints.where(
          (checkpoint) =>
              checkpoint.latitude != null && checkpoint.longitude != null,
        );
        if (firstMappable.isNotEmpty) {
          WidgetsBinding.instance.addPostFrameCallback(
            (_) => _select(firstMappable.first),
          );
        }
      }
    } catch (error) {
      if (mounted) setState(() => _error = '$error');
    } finally {
      provider.dispose();
      tenant.dispose();
      client.client.close();
    }
  }

  void _select(TelemetryCheckpoint checkpoint) {
    setState(() => _selectedCheckpointId = checkpoint.id);
    if (checkpoint.latitude != null && checkpoint.longitude != null) {
      _mapController.move(
        LatLng(checkpoint.latitude!, checkpoint.longitude!),
        16,
      );
    }
    final index = _view!.checkpoints.indexWhere(
      (value) => value.id == checkpoint.id,
    );
    if (index >= 0 && _tableController.hasClients) {
      _tableController.animateTo(
        index * 58.0,
        duration: const Duration(milliseconds: 260),
        curve: Curves.easeOut,
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final view = _view;
    return Scaffold(
      appBar: AppBar(
        title: Text('Telemetry · Car ${widget.competitor.carNumber ?? '—'}'),
      ),
      body: view == null
          ? Center(
              child: _error == null
                  ? const CircularProgressIndicator()
                  : Text('Unable to load telemetry: $_error'),
            )
          : LayoutBuilder(
              builder: (context, constraints) {
                final map = _buildMap(view);
                final table = _buildTable(view);
                return constraints.maxWidth > constraints.maxHeight
                    ? Row(
                        children: [
                          Expanded(child: map),
                          Expanded(child: table),
                        ],
                      )
                    : Column(
                        children: [
                          Expanded(child: map),
                          Expanded(child: table),
                        ],
                      );
              },
            ),
    );
  }

  Widget _buildMap(CompetitorTelemetryView view) {
    final markers = <Marker>[];
    for (final checkpoint in view.checkpoints) {
      if (checkpoint.latitude == null || checkpoint.longitude == null) continue;
      markers.add(
        Marker(
          point: LatLng(checkpoint.latitude!, checkpoint.longitude!),
          width: 140,
          height: 54,
          alignment: Alignment.topCenter,
          child: GestureDetector(
            onTap: () => _select(checkpoint),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Icon(
                  Icons.location_on,
                  color: _color(checkpoint.type),
                  size: 30,
                ),
                Container(
                  color: Colors.white.withValues(alpha: .9),
                  padding: const EdgeInsets.symmetric(horizontal: 3),
                  child: Text(
                    'CHKPT ${checkpoint.number ?? '—'}',
                    style: const TextStyle(
                      fontSize: 10,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      );
    }
    for (final record in view.telemetry) {
      TelemetryCheckpoint? checkpoint;
      for (final candidate in view.checkpoints) {
        if (candidate.id == record.checkpointId) {
          checkpoint = candidate;
          break;
        }
      }
      final color = _color(checkpoint?.type);
      for (final sample in record.samples) {
        if (sample.latitude == null || sample.longitude == null) continue;
        markers.add(
          Marker(
            point: LatLng(sample.latitude!, sample.longitude!),
            width: 10,
            height: 10,
            child: DecoratedBox(
              decoration: BoxDecoration(
                color: color,
                shape: BoxShape.circle,
                border: Border.all(color: Colors.white, width: 1),
              ),
            ),
          ),
        );
      }
      if (record.interceptLatitude != null &&
          record.interceptLongitude != null) {
        markers.add(
          Marker(
            point: LatLng(
              record.interceptLatitude!,
              record.interceptLongitude!,
            ),
            width: 20,
            height: 20,
            child: DecoratedBox(
              decoration: BoxDecoration(
                color: color,
                shape: BoxShape.circle,
                border: Border.all(color: Colors.black, width: 3),
                boxShadow: const [
                  BoxShadow(color: Colors.black38, blurRadius: 3),
                ],
              ),
            ),
          ),
        );
      }
    }
    final lines = view.telemetry
        .map(
          (record) => Polyline(
            points: record.samples
                .where((s) => s.latitude != null && s.longitude != null)
                .map((s) => LatLng(s.latitude!, s.longitude!))
                .toList(),
            color: Colors.deepPurple,
            strokeWidth: 3,
          ),
        )
        .where((line) => line.points.length > 1)
        .toList();
    return FlutterMap(
      mapController: _mapController,
      options: const MapOptions(
        initialCenter: LatLng(39.8283, -98.5795),
        initialZoom: 4,
      ),
      children: [
        TileLayer(
          urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
          userAgentPackageName: 'com.rallyapp.rallymaster',
        ),
        PolylineLayer(polylines: lines),
        MarkerLayer(markers: markers),
      ],
    );
  }

  Widget _buildTable(CompetitorTelemetryView view) => ListView.builder(
    controller: _tableController,
    itemCount: view.checkpoints.length,
    itemBuilder: (context, index) {
      final checkpoint = view.checkpoints[index];
      final records = view.telemetry
          .where((record) => record.checkpointId == checkpoint.id)
          .toList();
      return ListTile(
        selected: _selectedCheckpointId == checkpoint.id,
        selectedTileColor: Theme.of(context).colorScheme.primaryContainer,
        onTap: () => _select(checkpoint),
        title: Text(checkpoint.label),
        subtitle: Text(
          records.isEmpty
              ? 'No uploaded telemetry'
              : '${records.length} upload${records.length == 1 ? '' : 's'} · ${_formatTime(records.last.occurredAt)}',
        ),
        trailing: Icon(Icons.chevron_right, color: _color(checkpoint.type)),
      );
    },
  );

  Color _color(String? type) => switch (type) {
    'START' => Colors.green,
    'FINISH' => Colors.red,
    'TIMED_CONTROL' => Colors.blue,
    'OFFCOURSE_CONTROL' => Colors.amber.shade800,
    'TIME_CHECK' => Colors.cyan,
    'RESTART' => Colors.deepPurple,
    _ => Colors.grey,
  };

  static String _formatTime(String? value) {
    if (value == null) return 'time unavailable';
    final time = DateTime.tryParse(value)?.toLocal();
    if (time == null) return 'time unavailable';
    String pad(int number, [int width = 2]) =>
        number.toString().padLeft(width, '0');
    return '${pad(time.hour)}:${pad(time.minute)}:${pad(time.second)}.${pad(time.millisecond, 3)}';
  }
}
