package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.external.CompetitionCheckpointResultViewResponse;
import com.rallyapp.rallymaster.api.external.CompetitionResultCompetitorResponse;
import com.rallyapp.rallymaster.api.external.CompetitionResultsViewResponse;
import com.rallyapp.rallymaster.api.external.CompetitorEntryResponse;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.persistence.CompetitorCheckpointResultPersistence;
import com.rallyapp.rallymaster.spring.SessionContext;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Builds the live, server-authoritative scoring view used by RallyMaster clients. */
@Service
public class CompetitionResultsViewService {
  private final RallyEntryManagementService entries;
  private final CompetitorCheckpointResultPersistence results;

  public CompetitionResultsViewService(
      RallyEntryManagementService entries,
      CompetitorCheckpointResultPersistence results) {
    this.entries = entries;
    this.results = results;
  }

  @Transactional(readOnly = true)
  public CompetitionResultsViewResponse viewForRoute(Long routeId) {
    // This both verifies the selected organization owns the route and gives us
    // all registered teams, including those that have not reached a control.
    List<CompetitorEntryResponse> teams = entries.listForRoute(routeId);
    if (SessionContext.getCurrentOrganization() == null
        || SessionContext.getCurrentOrganization().getId() == null) {
      throw new AccessDeniedException("An organization context is required.");
    }
    Long organizationId = SessionContext.getCurrentOrganization().getId();
    Map<Long, List<CompetitorCheckpointResultEntity>> byEntry = results
        .findByOrganizationIdAndRoute_Id(organizationId, routeId).stream()
        .filter(result -> result.getRallyEntry() != null && result.getRallyEntry().getId() != null)
        .collect(Collectors.groupingBy(result -> result.getRallyEntry().getId()));

    List<CompetitionResultCompetitorResponse> competitors = teams.stream()
        .map(team -> summary(team, byEntry.getOrDefault(team.entryId(), List.of())))
        .sorted(Comparator.comparingLong(CompetitionResultCompetitorResponse::officialTotalScore)
            .thenComparing(CompetitionResultCompetitorResponse::carNumber,
                Comparator.nullsLast(Comparator.naturalOrder())))
        .toList();
    return new CompetitionResultsViewResponse(routeId, competitors);
  }

  private static CompetitionResultCompetitorResponse summary(
      CompetitorEntryResponse team,
      List<CompetitorCheckpointResultEntity> values) {
    List<CompetitionCheckpointResultViewResponse> checkpoints = values.stream()
        .sorted(Comparator.comparing(
            value -> value.getCheckpoint() == null ? null : value.getCheckpoint().getCheckpointNumber(),
            Comparator.nullsLast(Comparator.naturalOrder())))
        .map(CompetitionResultsViewService::checkpoint)
        .toList();
    long provisionalTotalScore = values.stream()
        .map(CompetitorCheckpointResultEntity::getServerPoints)
        .filter(value -> value != null)
        .mapToLong(Long::longValue)
        .sum();
    long officialTotalScore = values.stream().mapToLong(value ->
        value.getResolution() == null || value.getResolution().getFinalPoints() == null
            ? value.getServerPoints() == null ? 0L : value.getServerPoints()
            : value.getResolution().getFinalPoints()).sum();
    int reviewRequired = (int) values.stream()
        .filter(value -> value.getStatus() != null
            && "REVIEW_REQUIRED".equals(value.getStatus().getName()))
        .count();
    int completedTimedControls = (int) values.stream()
        .filter(value -> value.getCheckpoint() != null
            && value.getCheckpoint().getCheckpointType() != null
            && "TIMED_CONTROL".equals(value.getCheckpoint().getCheckpointType().getName()))
        .count();
    return new CompetitionResultCompetitorResponse(
        team.entryId(), team.carNumber(), lastName(team.driverLastName()),
        lastName(team.navigatorLastName()), provisionalTotalScore, officialTotalScore, completedTimedControls,
        reviewRequired, checkpoints);
  }

  private static CompetitionCheckpointResultViewResponse checkpoint(
      CompetitorCheckpointResultEntity value) {
    return new CompetitionCheckpointResultViewResponse(
        value.getId(),
        value.getCheckpoint() == null ? null : value.getCheckpoint().getId(),
        value.getCheckpoint() == null ? null : value.getCheckpoint().getCheckpointNumber(),
        value.getCheckpoint() == null || value.getCheckpoint().getCheckpointType() == null
            ? null : value.getCheckpoint().getCheckpointType().getName(),
        value.getClientActualArrivalEpochMillis(), value.getServerExpectedArrivalEpochMillis(),
        value.getClientPoints(), value.getServerPoints(),
        value.getClientResult() == null ? null : value.getClientResult().getName(),
        value.getServerResult() == null ? null : value.getServerResult().getName(),
        value.getStatus() == null ? null : value.getStatus().getName(),
        value.getResolution() == null || value.getResolution().getDecision() == null ? null : value.getResolution().getDecision().getName(),
        value.getResolution() == null ? null : value.getResolution().getFinalPoints(),
        value.getResolution() == null || value.getResolution().getFinalResult() == null ? null : value.getResolution().getFinalResult().getName(),
        value.getResolution() == null ? null : value.getResolution().getReason());
  }

  private static String fullName(String first, String last) {
    return ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
  }
  private static String lastName(String value) { return value == null ? "" : value.trim(); }
}
