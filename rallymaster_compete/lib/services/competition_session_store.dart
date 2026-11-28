import 'dart:convert';

import 'package:shared_preferences/shared_preferences.dart';

import '../models/competition_session.dart';

class CompetitionSessionStore {
  static const sessionMaxAge = Duration(days: 6);
  static const _key = 'active_competition_session';

  Future<CompetitionSession?> loadActive() async {
    final preferences = await SharedPreferences.getInstance();
    final encoded = preferences.getString(_key);
    if (encoded == null) return null;
    try {
      final session = CompetitionSession.fromJson(
        jsonDecode(encoded) as Map<String, dynamic>,
      );
      if (DateTime.now().isAfter(session.startedAt.add(sessionMaxAge))) {
        await preferences.remove(_key);
        return null;
      }
      return session;
    } catch (_) {
      // A corrupt session must never prevent starting a new event. Deliberately
      // leave route telemetry and scoring evidence untouched.
      await preferences.remove(_key);
      return null;
    }
  }

  Future<void> save(CompetitionSession session) async =>
      (await SharedPreferences.getInstance()).setString(
        _key,
        jsonEncode(session.toJson()),
      );

  /// Clears only the active-session pointer; diagnostic/scoring evidence is
  /// retained for later telemetry upload or review.
  Future<void> clear() async =>
      (await SharedPreferences.getInstance()).remove(_key);
}
