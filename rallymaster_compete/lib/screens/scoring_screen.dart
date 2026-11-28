import 'package:material_ui/material_ui.dart';

import '../models/competition_session.dart';
import '../models/discovered_rally.dart';
import 'downloaded_checkpoints_screen.dart';

/// The normal, driver-facing competition screen.
///
/// It deliberately shares the live detection and offline scoring engine with
/// [DownloadedCheckpointsScreen], which remains available as a diagnostic UI.
class ScoringScreen extends StatelessWidget {
  const ScoringScreen({
    super.key,
    required this.rally,
    required this.route,
    required this.carNumber,
    this.entryId,
    this.deviceRole = 'PRIMARY',
    this.initialSession,
  });

  final DiscoveredRally rally;
  final DiscoveredRoute route;
  final int carNumber;
  final int? entryId;
  final String deviceRole;
  final CompetitionSession? initialSession;

  @override
  Widget build(BuildContext context) => DownloadedCheckpointsScreen(
    rally: rally,
    route: route,
    carNumber: carNumber,
    entryId: entryId,
    deviceRole: deviceRole,
    initialSession: initialSession,
    scoringMode: true,
  );
}
