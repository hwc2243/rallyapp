import 'dart:convert';

import 'package:shared_preferences/shared_preferences.dart';

import '../models/pending_result_submission.dart';

class ResultSubmissionQueue {
  static String _key(int routeId, String runId) =>
      'result_queue_${routeId}_$runId';
  Future<List<PendingResultSubmission>> load(int routeId, String runId) async {
    final raw = (await SharedPreferences.getInstance()).getString(
      _key(routeId, runId),
    );
    if (raw == null) return const [];
    try {
      return (jsonDecode(raw) as List)
          .map(
            (v) => PendingResultSubmission.fromJson(v as Map<String, dynamic>),
          )
          .toList();
    } catch (_) {
      return const [];
    }
  }

  Future<void> save(
    int routeId,
    String runId,
    Iterable<PendingResultSubmission> values,
  ) async => (await SharedPreferences.getInstance()).setString(
    _key(routeId, runId),
    jsonEncode(values.map((v) => v.toJson()).toList()),
  );
}
