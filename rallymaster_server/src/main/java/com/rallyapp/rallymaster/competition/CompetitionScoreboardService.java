package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.scoreboard.CompetitionScoreboardResponse;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CheckpointCheckpointType;
import com.rallyapp.rallymaster.model.RouteStatus;
import com.rallyapp.rallymaster.persistence.CheckpointPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorCheckpointResultPersistence;
import com.rallyapp.rallymaster.persistence.RallyEntryPersistence;
import com.rallyapp.rallymaster.persistence.RoutePersistence;
import com.rallyapp.rallymaster.spring.SessionContext;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompetitionScoreboardService {
  private final RoutePersistence routes;
  private final RallyEntryPersistence entries;
  private final CheckpointPersistence checkpoints;
  private final CompetitorCheckpointResultPersistence results;
  private final CompetitionDeviceCredentialAuthority credentials;

  public CompetitionScoreboardService(RoutePersistence routes, RallyEntryPersistence entries,
      CheckpointPersistence checkpoints, CompetitorCheckpointResultPersistence results,
      CompetitionDeviceCredentialAuthority credentials) {
    this.routes = routes; this.entries = entries; this.checkpoints = checkpoints;
    this.results = results; this.credentials = credentials;
  }

  @Transactional(readOnly = true)
  public CompetitionScoreboardResponse organizerView(Long routeId) {
    if (SessionContext.getCurrentOrganization() == null
        || SessionContext.getCurrentOrganization().getId() == null) {
      throw new AccessDeniedException("An organization context is required.");
    }
    return build(routeId, SessionContext.getCurrentOrganization().getId());
  }
  @Transactional(readOnly = true)
  public CompetitionScoreboardResponse organizerReviewView(Long routeId) {
    if (SessionContext.getCurrentOrganization() == null
        || SessionContext.getCurrentOrganization().getId() == null) {
      throw new AccessDeniedException("An organization context is required.");
    }
    return build(routeId, SessionContext.getCurrentOrganization().getId(), true);
  }

  @Transactional(readOnly = true)
  public CompetitionScoreboardResponse competitorView(Long routeId, String authorization) {
    RallyEntryEntity entry = credentials.authorize(authorization, routeId, false);
    return build(routeId, entry.getOrganizationId());
  }

  private CompetitionScoreboardResponse build(Long routeId, Long organizationId) { return build(routeId, organizationId, false); }

  private CompetitionScoreboardResponse build(Long routeId, Long organizationId, boolean includeAll) {
    RouteEntity route = routes.findById(routeId)
        .orElseThrow(() -> new AccessDeniedException("Route unavailable."));
    if (!organizationId.equals(route.getOrganizationId())) throw new AccessDeniedException("Route unavailable.");
    List<CheckpointEntity> controls = checkpoints.findAllForRoute(routeId).stream()
        .filter(value -> includeAll || value.getCheckpointType() == CheckpointCheckpointType.TIMED_CONTROL)
        .sorted(Comparator.comparing(CheckpointEntity::getCheckpointNumber,
            Comparator.nullsLast(Comparator.naturalOrder())))
        .toList();
    Map<Long, Map<Long, CompetitorCheckpointResultEntity>> byEntry = results
        .findByOrganizationIdAndRoute_Id(organizationId, routeId).stream()
        .filter(value -> value.getRallyEntry() != null && value.getRallyEntry().getId() != null
            && value.getCheckpoint() != null && value.getCheckpoint().getId() != null)
        .collect(Collectors.groupingBy(value -> value.getRallyEntry().getId(), Collectors.toMap(
            value -> value.getCheckpoint().getId(), value -> value, (first, ignored) -> first)));
    List<CompetitionScoreboardResponse.CompetitorRow> rows = entries
        .findByOrganizationIdAndRoute_Id(organizationId, routeId).stream()
        .sorted(Comparator.comparing(RallyEntryEntity::getCarNumber,
            Comparator.nullsLast(Comparator.naturalOrder())))
        .map(entry -> row(entry, controls, byEntry.getOrDefault(entry.getId(), Map.of()), includeAll))
        .toList();
    return new CompetitionScoreboardResponse(routeId, route.getStatus() == RouteStatus.COMPLETED,
        controls.stream().map(value -> new CompetitionScoreboardResponse.CheckpointColumn(
            value.getId(), value.getCheckpointNumber())).toList(), rows);
  }

  private static CompetitionScoreboardResponse.CompetitorRow row(RallyEntryEntity entry,
      List<CheckpointEntity> controls, Map<Long, CompetitorCheckpointResultEntity> results, boolean includeAll) {
    List<Long> points = controls.stream().map(control -> {
      if (includeAll && control.getCheckpointType() != CheckpointCheckpointType.TIMED_CONTROL) return null;
      CompetitorCheckpointResultEntity result = results.get(control.getId());
      if (result == null) return null;
      return result.getResolution() != null && result.getResolution().getFinalPoints() != null
          ? result.getResolution().getFinalPoints() : result.getServerPoints();
    }).toList();
    long total = points.stream().filter(value -> value != null).mapToLong(Long::longValue).sum();
    return new CompetitionScoreboardResponse.CompetitorRow(entry.getCarNumber(), points, total);
  }
}
