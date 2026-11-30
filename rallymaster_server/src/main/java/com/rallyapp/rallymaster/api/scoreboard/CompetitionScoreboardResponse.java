package com.rallyapp.rallymaster.api.scoreboard;

import java.util.List;

/** Public, read-only route scoreboard with no competitor identity details. */
public record CompetitionScoreboardResponse(
    Long routeId, boolean finalResults, List<CheckpointColumn> checkpoints,
    List<CompetitorRow> competitors) {
  public record CheckpointColumn(Long checkpointId, Long checkpointNumber) {}
  public record CompetitorRow(Long carNumber, List<Long> points, long totalPoints) {}
}
