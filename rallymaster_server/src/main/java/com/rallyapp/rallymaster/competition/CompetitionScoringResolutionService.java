package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.external.CompetitionCheckpointResolutionRequest;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResolutionEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointBackupEvidenceEntity;
import com.rallyapp.rallymaster.entity.RouteCheckpointDispositionEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionDecision;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionFinalResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultStatus;
import com.rallyapp.rallymaster.model.RouteStatus;
import com.rallyapp.rallymaster.model.RouteCheckpointDispositionDisposition;
import com.rallyapp.rallymaster.model.RouteTimingPlanScoringUnit;
import com.rallyapp.rallymaster.persistence.CompetitorCheckpointBackupEvidencePersistence;
import com.rallyapp.rallymaster.persistence.CompetitorCheckpointResolutionPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorCheckpointResultPersistence;
import com.rallyapp.rallymaster.persistence.RouteCheckpointDispositionPersistence;
import com.rallyapp.rallymaster.persistence.RouteTimingPlanPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorTimeAllowanceSnapshotPersistence;
import com.rallyapp.rallymaster.persistence.RoutePersistence;
import com.rallyapp.rallymaster.persistence.RallyEntryPersistence;
import com.rallyapp.rallymaster.spring.SessionContext;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.NoSuchElementException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Applies and removes auditable RallyMaster score rulings. */
@Service
public class CompetitionScoringResolutionService {
  private final RoutePersistence routes;
  private final CompetitorCheckpointResultPersistence results;
  private final CompetitorCheckpointResolutionPersistence resolutions;
  private final CompetitorCheckpointBackupEvidencePersistence backupEvidence;
  private final RouteCheckpointDispositionPersistence dispositions;
  private final RouteTimingPlanPersistence timingPlans;
  private final RallyEntryPersistence entries;
  private final CompetitorTimeAllowanceSnapshotPersistence allowanceSnapshots;
  private final CompetitionAlertService alerts;

  public CompetitionScoringResolutionService(RoutePersistence routes,
      CompetitorCheckpointResultPersistence results,
      CompetitorCheckpointResolutionPersistence resolutions,
      CompetitorCheckpointBackupEvidencePersistence backupEvidence,
      RouteCheckpointDispositionPersistence dispositions,
      RouteTimingPlanPersistence timingPlans, RallyEntryPersistence entries,
      CompetitorTimeAllowanceSnapshotPersistence allowanceSnapshots,
      CompetitionAlertService alerts) {
    this.routes = routes;
    this.results = results;
    this.resolutions = resolutions;
    this.backupEvidence = backupEvidence;
    this.dispositions = dispositions;
    this.timingPlans = timingPlans;
    this.entries = entries;
    this.allowanceSnapshots = allowanceSnapshots;
    this.alerts = alerts;
  }

  @Transactional
  public void resolve(Long routeId, Long resultId, CompetitionCheckpointResolutionRequest request) {
    RouteEntity route = authorizedRoute(routeId);
    ensureMutable(route);
    CompetitorCheckpointResultEntity result = resultForRoute(route, resultId);
    if (result.getCheckpoint() == null || result.getCheckpoint().getCheckpointType() == null
        || !"TIMED_CONTROL".equals(result.getCheckpoint().getCheckpointType().getName())) {
      throw new IllegalArgumentException("Only timed-control results can be resolved.");
    }
    CompetitorCheckpointResolutionDecision decision = decision(request == null ? null : request.decision());
    CompetitorCheckpointResolutionEntity resolution = resolutions
        .findFirstByOrganizationIdAndCheckpointResultId(route.getOrganizationId(), resultId);
    if (resolution == null) resolution = new CompetitorCheckpointResolutionEntity();
    resolution.setOrganizationId(route.getOrganizationId());
    resolution.setCheckpointResult(result);
    resolution.setDecision(decision);
    resolution.setReason(normalize(request.reason()));
    resolution.setResolvedAt(LocalDateTime.now(ZoneOffset.UTC));
    resolution.setResolvedByUserId(SessionContext.getCurrentUser() == null
        ? null : SessionContext.getCurrentUser().getId());
    switch (decision) {
      case ACCEPT_SERVER -> {
        resolution.setFinalPoints(result.getServerPoints());
        resolution.setFinalResult(finalResult(result.getServerResult() == null ? null : result.getServerResult().getName()));
      }
      case ACCEPT_COMPETITOR -> {
        resolution.setFinalPoints(result.getClientPoints());
        resolution.setFinalResult(finalResult(result.getClientResult() == null ? null : result.getClientResult().getName()));
      }
      case ACCEPT_BACKUP -> {
        CompetitorCheckpointBackupEvidenceEntity evidence = backupEvidence
            .findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(route.getOrganizationId(),
                result.getRallyEntry().getId(), result.getCheckpoint().getId());
        if (evidence == null || evidence.getActualArrivalEpochMillis() == null
            || result.getServerExpectedArrivalEpochMillis() == null) {
          throw new IllegalArgumentException("No backup evidence is available for this control.");
        }
        var snapshot = allowanceSnapshots.findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(
            route.getOrganizationId(), result.getRallyEntry().getId(), result.getCheckpoint().getId());
        long appliedTa = snapshot == null || snapshot.getAmountMillis() == null
            ? result.getServerAppliedTaMillis() == null ? 0L : result.getServerAppliedTaMillis()
            : snapshot.getAmountMillis();
        long baselineExpected = result.getServerExpectedArrivalEpochMillis()
            - (result.getServerAppliedTaMillis() == null ? 0L : result.getServerAppliedTaMillis());
        long variance = evidence.getActualArrivalEpochMillis() - (baselineExpected + appliedTa);
        long unit = timingPlans.findFirstByOrganizationIdAndRouteId(route.getOrganizationId(), route.getId())
            .getScoringUnit() == RouteTimingPlanScoringUnit.CENTS ? 600L : 1_000L;
        long points = Math.abs(variance) / unit;
        if (route.getMaximumCheckpointScore() != null) points = Math.min(points, route.getMaximumCheckpointScore());
        resolution.setFinalPoints(points);
        resolution.setFinalResult(finalResult(variance > 0 ? "LATE" : variance < 0 ? "EARLY" : "ON_TIME"));
      }
      case MANUAL_OVERRIDE -> {
        if (request.manualPoints() == null || request.manualPoints() < 0 || request.manualResult() == null
            || normalize(request.reason()) == null) {
          throw new IllegalArgumentException("Manual points, result, and a reason are required.");
        }
        resolution.setFinalPoints(request.manualPoints());
        resolution.setFinalResult(finalResult(request.manualResult()));
      }
      case EXCLUDE -> {
        if (normalize(request.reason()) == null) throw new IllegalArgumentException("A reason is required to exclude a control.");
        resolution.setFinalPoints(0L);
        resolution.setFinalResult(CompetitorCheckpointResolutionFinalResult.EXCLUDED);
      }
    }
    resolutions.save(resolution);
    result.setStatus(CompetitorCheckpointResultStatus.OVERRIDDEN);
    results.save(result);
  }

  @Transactional
  public void clear(Long routeId, Long resultId) {
    RouteEntity route = authorizedRoute(routeId);
    ensureMutable(route);
    CompetitorCheckpointResultEntity result = resultForRoute(route, resultId);
    CompetitorCheckpointResolutionEntity resolution = resolutions
        .findFirstByOrganizationIdAndCheckpointResultId(route.getOrganizationId(), resultId);
    if (resolution != null) resolutions.delete(resolution);
    result.setStatus(equal(result.getClientPoints(), result.getServerPoints())
        ? CompetitorCheckpointResultStatus.MATCHED
        : CompetitorCheckpointResultStatus.REVIEW_REQUIRED);
    results.save(result);
  }

  @Transactional
  public void finalizeRoute(Long routeId) {
    RouteEntity route = authorizedRoute(routeId);
    ensureMutable(route);
    boolean unresolved = results.findByOrganizationIdAndRoute_Id(route.getOrganizationId(), routeId).stream()
        .anyMatch(result -> result.getStatus() == CompetitorCheckpointResultStatus.REVIEW_REQUIRED);
    if (unresolved) throw new IllegalStateException("Resolve all review-required controls before finalizing.");
    // Every non-dropped timed control must have a result for every registered team.
    // This prevents a missing crossing from being silently treated as zero points.
    var routeEntries = entries.findByOrganizationIdAndRoute_Id(route.getOrganizationId(), routeId);
    if (routeEntries != null) {
      var timed = route.getItems().stream()
          .filter(item -> item instanceof com.rallyapp.rallymaster.entity.CheckpointEntity checkpoint
              && checkpoint.getCheckpointType() != null
              && "TIMED_CONTROL".equals(checkpoint.getCheckpointType().getName()))
          .map(item -> (com.rallyapp.rallymaster.entity.CheckpointEntity) item).toList();
      for (var checkpoint : timed) {
        RouteCheckpointDispositionEntity disposition = dispositions
            .findFirstByOrganizationIdAndRouteIdAndCheckpointId(route.getOrganizationId(), routeId, checkpoint.getId());
        if (disposition != null && disposition.getDisposition() == RouteCheckpointDispositionDisposition.DROPPED) continue;
        for (var entry : routeEntries) {
          if (results.findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(
              route.getOrganizationId(), entry.getId(), checkpoint.getId()) == null) {
            throw new IllegalStateException("Every team must have a result for timed control "
                + checkpoint.getCheckpointNumber() + ", or drop that control for everyone.");
          }
        }
      }
    }
    route.setStatus(RouteStatus.COMPLETED);
    routes.save(route);
    alerts.expireForRoute(route.getOrganizationId(), routeId);
  }

  /** Drops a timed control route-wide; it remains visible but is excluded from totals. */
  @Transactional
  public void dropControl(Long routeId, Long checkpointId, String reason) {
    RouteEntity route = authorizedRoute(routeId);
    ensureMutable(route);
    if (normalize(reason) == null) throw new IllegalArgumentException("A reason is required to drop a control.");
    var checkpoint = route.getItems().stream()
        .filter(item -> item instanceof com.rallyapp.rallymaster.entity.CheckpointEntity)
        .map(item -> (com.rallyapp.rallymaster.entity.CheckpointEntity) item)
        .filter(item -> checkpointId.equals(item.getId()) && item.getCheckpointType() != null
            && "TIMED_CONTROL".equals(item.getCheckpointType().getName()))
        .findFirst().orElseThrow(() -> new NoSuchElementException("Timed control not found."));
    RouteCheckpointDispositionEntity value = dispositions
        .findFirstByOrganizationIdAndRouteIdAndCheckpointId(route.getOrganizationId(), routeId, checkpointId);
    if (value == null) value = new RouteCheckpointDispositionEntity();
    value.setOrganizationId(route.getOrganizationId()); value.setRoute(route); value.setCheckpoint(checkpoint);
    value.setDisposition(RouteCheckpointDispositionDisposition.DROPPED); value.setReason(normalize(reason));
    value.setChangedAt(LocalDateTime.now(ZoneOffset.UTC));
    value.setChangedByUserId(SessionContext.getCurrentUser() == null ? null : SessionContext.getCurrentUser().getId());
    dispositions.save(value);
  }

  private static void ensureMutable(RouteEntity route) {
    if (route.getStatus() == RouteStatus.COMPLETED) throw new IllegalStateException("Results are finalized.");
  }

  private RouteEntity authorizedRoute(Long routeId) {
    Long organizationId = SessionContext.getCurrentOrganization() == null ? null
        : SessionContext.getCurrentOrganization().getId();
    if (organizationId == null) throw new AccessDeniedException("An organization context is required.");
    RouteEntity route = routes.findById(routeId).orElseThrow(() -> new NoSuchElementException("Route not found."));
    if (!organizationId.equals(route.getOrganizationId())) throw new AccessDeniedException("Access denied.");
    return route;
  }

  private CompetitorCheckpointResultEntity resultForRoute(RouteEntity route, Long resultId) {
    CompetitorCheckpointResultEntity result = results.findById(resultId)
        .orElseThrow(() -> new NoSuchElementException("Checkpoint result not found."));
    if (result.getRoute() == null || !route.getId().equals(result.getRoute().getId())) {
      throw new NoSuchElementException("Checkpoint result not found.");
    }
    return result;
  }

  private static CompetitorCheckpointResolutionDecision decision(String value) {
    try { return CompetitorCheckpointResolutionDecision.fromValue(value); }
    catch (Exception ex) { throw new IllegalArgumentException("Choose a valid resolution."); }
  }
  private static CompetitorCheckpointResolutionFinalResult finalResult(String value) {
    try { return CompetitorCheckpointResolutionFinalResult.fromValue(value); }
    catch (Exception ex) { throw new IllegalArgumentException("Choose EARLY, LATE, or ON_TIME."); }
  }
  private static boolean equal(Long left, Long right) { return left == null ? right == null : left.equals(right); }
  private static String normalize(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
