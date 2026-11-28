package com.rallyapp.rallymaster.api.external;

import java.util.List;

/** Current result summary and scored-control detail for one registered car. */
public record CompetitionResultCompetitorResponse(
    Long entryId,
    Long carNumber,
    String driverName,
    String navigatorName,
    long provisionalTotalScore,
    long officialTotalScore,
    int completedTimedControls,
    int reviewRequiredCount,
    List<CompetitionCheckpointResultViewResponse> checkpointResults) {}
