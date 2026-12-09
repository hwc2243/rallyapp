import 'dart:convert';

import 'package:shared_preferences/shared_preferences.dart';

import '../models/pending_sos.dart';

class SosQueue {
  static String _key(int routeId, String runId) =>
      'sos_queue_${routeId}_$runId';

  Future<List<PendingSos>> load(int routeId, String runId) async {
    final raw = (await SharedPreferences.getInstance()).getString(
      _key(routeId, runId),
    );
    if (raw == null) return const [];
    try {
      return (jsonDecode(raw) as List)
          .map((value) => PendingSos.fromJson(value as Map<String, dynamic>))
          .toList();
    } catch (_) {
      return const [];
    }
  }

  Future<void> save(
    int routeId,
    String runId,
    Iterable<PendingSos> values,
  ) async {
    await (await SharedPreferences.getInstance()).setString(
      _key(routeId, runId),
      jsonEncode(values.map((value) => value.toJson()).toList()),
    );
  }
}
