package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.external.CompetitionCheckpointResolutionRequest;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResolutionEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionDecision;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionFinalResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultStatus;
import com.rallyapp.rallymaster.model.RouteStatus;
import com.rallyapp.rallymaster.persistence.CompetitorCheckpointResolutionPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorCheckpointResultPersistence;
import com.rallyapp.rallymaster.persistence.RoutePersistence;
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

  public CompetitionScoringResolutionService(RoutePersistence routes,
      CompetitorCheckpointResultPersistence results,
      CompetitorCheckpointResolutionPersistence resolutions) {
    this.routes = routes;
    this.results = results;
    this.resolutions = resolutions;
  }

  @Transactional
  public void resolve(Long routeId, Long resultId, CompetitionCheckpointResolutionRequest request) {
    RouteEntity route = authorizedRoute(routeId);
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
    boolean unresolved = results.findByOrganizationIdAndRoute_Id(route.getOrganizationId(), routeId).stream()
        .anyMatch(result -> result.getStatus() == CompetitorCheckpointResultStatus.REVIEW_REQUIRED);
    if (unresolved) throw new IllegalStateException("Resolve all review-required controls before finalizing.");
    route.setStatus(RouteStatus.COMPLETED);
    routes.save(route);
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
