class CompetitionResultsView {
  const CompetitionResultsView({
    required this.routeId,
    required this.competitors,
  });

  factory CompetitionResultsView.fromJson(Map<String, dynamic> json) =>
      CompetitionResultsView(
        routeId: (json['routeId'] as num).toInt(),
        competitors: (json['competitors'] as List<dynamic>? ?? const [])
            .map(
              (value) => CompetitionResultCompetitor.fromJson(
                value as Map<String, dynamic>,
              ),
            )
            .toList(growable: false),
      );

  final int routeId;
  final List<CompetitionResultCompetitor> competitors;
}

class CompetitionResultCompetitor {
  const CompetitionResultCompetitor({
    required this.entryId,
    required this.carNumber,
    required this.driverName,
    required this.navigatorName,
    required this.provisionalTotalScore,
    required this.officialTotalScore,
    required this.completedTimedControls,
    required this.reviewRequiredCount,
    required this.checkpointResults,
  });

  factory CompetitionResultCompetitor.fromJson(
    Map<String, dynamic> json,
  ) => CompetitionResultCompetitor(
    entryId: (json['entryId'] as num).toInt(),
    carNumber: (json['carNumber'] as num?)?.toInt(),
    driverName: json['driverName'] as String? ?? '',
    navigatorName: json['navigatorName'] as String? ?? '',
    provisionalTotalScore:
        (json['provisionalTotalScore'] as num?)?.toInt() ?? 0,
    officialTotalScore: (json['officialTotalScore'] as num?)?.toInt() ?? 0,
    completedTimedControls:
        (json['completedTimedControls'] as num?)?.toInt() ?? 0,
    reviewRequiredCount: (json['reviewRequiredCount'] as num?)?.toInt() ?? 0,
    checkpointResults: (json['checkpointResults'] as List<dynamic>? ?? const [])
        .map(
          (value) => CompetitionCheckpointResult.fromJson(
            value as Map<String, dynamic>,
          ),
        )
        .toList(growable: false),
  );

  final int entryId;
  final int? carNumber;
  final String driverName;
  final String navigatorName;
  final int provisionalTotalScore;
  final int officialTotalScore;
  final int completedTimedControls;
  final int reviewRequiredCount;
  final List<CompetitionCheckpointResult> checkpointResults;
}

class CompetitionCheckpointResult {
  const CompetitionCheckpointResult({
    required this.checkpointId,
    required this.checkpointNumber,
    required this.checkpointType,
    required this.actualArrivalEpochMillis,
    required this.expectedArrivalEpochMillis,
    required this.serverPoints,
    required this.status,
    required this.resultId,
    required this.resolutionDecision,
    required this.finalPoints,
    required this.finalResult,
    required this.resolutionReason,
  });

  factory CompetitionCheckpointResult.fromJson(Map<String, dynamic> json) =>
      CompetitionCheckpointResult(
        checkpointId: (json['checkpointId'] as num?)?.toInt(),
        checkpointNumber: (json['checkpointNumber'] as num?)?.toInt(),
        checkpointType: json['checkpointType'] as String?,
        actualArrivalEpochMillis:
            (json['clientActualArrivalEpochMillis'] as num?)?.toInt(),
        expectedArrivalEpochMillis:
            (json['serverExpectedArrivalEpochMillis'] as num?)?.toInt(),
        serverPoints: (json['serverPoints'] as num?)?.toInt(),
        status: json['status'] as String?,
        resultId: (json['resultId'] as num?)?.toInt(),
        resolutionDecision: json['resolutionDecision'] as String?,
        finalPoints: (json['finalPoints'] as num?)?.toInt(),
        finalResult: json['finalResult'] as String?,
        resolutionReason: json['resolutionReason'] as String?,
      );

  final int? checkpointId;
  final int? checkpointNumber;
  final String? checkpointType;
  final int? actualArrivalEpochMillis;
  final int? expectedArrivalEpochMillis;
  final int? serverPoints;
  final String? status;
  final int? resultId;
  final String? resolutionDecision;
  final int? finalPoints;
  final String? finalResult;
  final String? resolutionReason;
}
