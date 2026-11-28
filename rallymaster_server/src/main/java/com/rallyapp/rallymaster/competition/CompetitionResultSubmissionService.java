package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.compete.CompetitionCheckpointResultSubmissionRequest;
import com.rallyapp.rallymaster.api.compete.CompetitionCheckpointResultSubmissionResponse;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.entity.CompetitorTimeAllowanceEntity;
import com.rallyapp.rallymaster.entity.RallyConfigurationEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.entity.RouteTimingPlanEntity;
import com.rallyapp.rallymaster.entity.RouteTimingPointEntity;
import com.rallyapp.rallymaster.model.CheckpointCheckpointType;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultClientResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultServerResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultStatus;
import com.rallyapp.rallymaster.model.RouteStatus;
import com.rallyapp.rallymaster.persistence.CheckpointPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorCheckpointResultPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorTimeAllowancePersistence;
import com.rallyapp.rallymaster.persistence.RallyConfigurationPersistence;
import com.rallyapp.rallymaster.persistence.RallyEntryPersistence;
import com.rallyapp.rallymaster.persistence.RoutePersistence;
import com.rallyapp.rallymaster.persistence.RouteTimingPlanPersistence;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Server-authoritative scoring and client-score comparison for competing devices. */
@Service
public class CompetitionResultSubmissionService {
  private final RoutePersistence routes;
  private final RallyEntryPersistence entries;
  private final CheckpointPersistence checkpoints;
  private final RouteTimingPlanPersistence plans;
  private final RallyConfigurationPersistence configurations;
  private final CompetitorCheckpointResultPersistence results;
  private final CompetitorTimeAllowancePersistence allowances;

  public CompetitionResultSubmissionService(RoutePersistence routes, RallyEntryPersistence entries,
      CheckpointPersistence checkpoints, RouteTimingPlanPersistence plans,
      RallyConfigurationPersistence configurations, CompetitorCheckpointResultPersistence results,
      CompetitorTimeAllowancePersistence allowances) {
    this.routes = routes; this.entries = entries; this.checkpoints = checkpoints;
    this.plans = plans; this.configurations = configurations; this.results = results;
    this.allowances = allowances;
  }

  @Transactional
  public CompetitionCheckpointResultSubmissionResponse submitResult(Long routeId, String deviceId,
      CompetitionCheckpointResultSubmissionRequest request) {
    requireResult(request);
    RouteEntity route = authorizedRoute(routeId, deviceId);
    RallyEntryEntity entry = entry(routeId, deviceId);
    CompetitorCheckpointResultEntity prior = results
        .findFirstByOrganizationIdAndRallyEntryIdAndSubmissionId(
            entry.getOrganizationId(), entry.getId(), request.submissionId());
    if (prior != null) return response(prior);
    CheckpointEntity checkpoint = checkpoints.findById(request.checkpointId())
        .orElseThrow(() -> new CompetitionResultSubmissionException("Checkpoint was not found."));
    boolean timedControl = checkpoint.getCheckpointType() == CheckpointCheckpointType.TIMED_CONTROL;
    boolean progressCheckpoint = checkpoint.getCheckpointType() == CheckpointCheckpointType.START
        || checkpoint.getCheckpointType() == CheckpointCheckpointType.RESTART
        || checkpoint.getCheckpointType() == CheckpointCheckpointType.FINISH;
    if (checkpoint.getRoute() == null || !routeId.equals(checkpoint.getRoute().getId())
        || (!timedControl && !progressCheckpoint)) {
      throw new CompetitionResultSubmissionException(
          "Only timed controls, START, RESTART, and FINISH may be submitted.");
    }
    CompetitorCheckpointResultEntity scored = results
        .findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(
            entry.getOrganizationId(), entry.getId(), checkpoint.getId());
    if (scored != null) return response(scored);
    RouteTimingPlanEntity plan = plans.findFirstByOrganizationIdAndRouteId(entry.getOrganizationId(), routeId);
    RallyConfigurationEntity configuration = configurations.findFirstByRally_Id(route.getRally().getId());
    if (timedControl && (plan == null || request.timingPlanVersion() == null
        || !request.timingPlanVersion().equals(plan.getVersion()))) {
      throw new CompetitionResultSubmissionException("The timing plan is no longer current.");
    }
    RouteTimingPointEntity timing = timedControl ? plan.getPoints().stream()
        .filter(point -> point.getRouteItem() != null && checkpoint.getId().equals(point.getRouteItem().getId()))
        .findFirst().orElseThrow(() -> new CompetitionResultSubmissionException("Checkpoint timing is unavailable.")) : null;
    if (timedControl && (configuration == null || timing.getCarZeroIdealArrivalEpochMillis() == null)) {
      throw new CompetitionResultSubmissionException("Route scoring configuration is unavailable.");
    }
    // The client holds a mutable segment TA until this checkpoint is locked.
    // Store that immutable snapshot atomically with the checkpoint result.
    long appliedTa = timedControl ? request.clientAppliedTaMillis() : 0L;
    long actual = request.actualArrival().toEpochMilli();
    long carInterval = configuration == null || configuration.getCarStartIntervalMillis() == null ? 60_000L
        : configuration.getCarStartIntervalMillis();
    long expected = timedControl
        ? timing.getCarZeroIdealArrivalEpochMillis() + entry.getCarNumber() * carInterval + appliedTa
        : actual;
    long variance = timedControl ? actual - expected : 0L;
    long unit = plan != null && "CENTS".equals(plan.getScoringUnit() == null ? null : plan.getScoringUnit().getName()) ? 600L : 1_000L;
    long points = timedControl ? Math.abs(variance) / unit : 0L;
    Long maximum = route.getMaximumCheckpointScore() == null
        ? configuration.getMaximumCheckpointScore() : route.getMaximumCheckpointScore();
    if (timedControl && maximum != null) points = Math.min(points, maximum);

    CompetitorCheckpointResultEntity entity = new CompetitorCheckpointResultEntity();
    entity.setOrganizationId(entry.getOrganizationId()); entity.setRallyEntry(entry); entity.setRoute(route);
    entity.setCheckpoint(checkpoint); entity.setSubmissionId(request.submissionId());
    entity.setSubmittedAt(request.actualArrival().atZone(ZoneOffset.UTC).toLocalDateTime());
    entity.setProcessedAt(java.time.LocalDateTime.now(ZoneOffset.UTC));
    entity.setClientCalculationVersion(request.calculationVersion()); entity.setTimingPlanVersion(plan == null ? null : plan.getVersion());
    entity.setClientActualArrivalEpochMillis(actual); entity.setClientExpectedArrivalEpochMillis(request.clientExpectedArrivalEpochMillis());
    entity.setClientAppliedTaMillis(request.clientAppliedTaMillis()); entity.setClientVarianceMillis(request.clientVarianceMillis());
    entity.setClientPoints(request.clientPoints()); entity.setClientResult(clientResult(request.clientResult()));
    entity.setServerActualArrivalEpochMillis(actual); entity.setServerExpectedArrivalEpochMillis(expected);
    entity.setServerAppliedTaMillis(appliedTa); entity.setServerVarianceMillis(variance); entity.setServerPoints(points);
    entity.setServerResult(serverResult(variance));
    entity.setStatus(points == request.clientPoints() ? CompetitorCheckpointResultStatus.MATCHED
        : CompetitorCheckpointResultStatus.REVIEW_REQUIRED);
    CompetitorCheckpointResultEntity saved = results.save(entity);
    if (!timedControl) return response(saved);
    CompetitorTimeAllowanceEntity allowance = new CompetitorTimeAllowanceEntity();
    allowance.setOrganizationId(entry.getOrganizationId()); allowance.setRallyEntry(entry); allowance.setRoute(route);
    allowance.setSubmissionId(request.submissionId());
    allowance.setCheckpoint(checkpoint);
    allowance.setRecordedAt(request.actualArrival().atZone(ZoneOffset.UTC).toLocalDateTime());
    allowance.setAmountMillis(appliedTa);
    allowances.save(allowance);
    return response(saved);
  }

  private RouteEntity authorizedRoute(Long routeId, String deviceId) {
    if (routeId == null || blank(deviceId)) throw new CompetitionAuthenticationException();
    RouteEntity route = routes.findById(routeId).orElseThrow(CompetitionAuthenticationException::new);
    if (route.getStatus() != RouteStatus.ACTIVE) throw new CompetitionAuthenticationException();
    return route;
  }
  private RallyEntryEntity entry(Long routeId, String deviceId) {
    RallyEntryEntity entry = entries.findFirstByRouteAndPrimaryDeviceId(routeId, deviceId);
    if (entry == null) throw new CompetitionAuthenticationException(); return entry;
  }
  private static void requireResult(CompetitionCheckpointResultSubmissionRequest value) {
    if (value == null || blank(value.submissionId()) || value.checkpointId() == null || value.actualArrival() == null
        || value.clientPoints() == null || value.clientResult() == null || value.clientVarianceMillis() == null
        || value.clientExpectedArrivalEpochMillis() == null || value.clientAppliedTaMillis() == null) {
      throw new CompetitionResultSubmissionException("A complete checkpoint result is required.");
    }
  }
  private static boolean blank(String value) { return value == null || value.isBlank(); }
  private static CompetitorCheckpointResultServerResult serverResult(long variance) {
    return variance > 0 ? CompetitorCheckpointResultServerResult.LATE
        : variance < 0 ? CompetitorCheckpointResultServerResult.EARLY : CompetitorCheckpointResultServerResult.ON_TIME;
  }
  private static CompetitorCheckpointResultClientResult clientResult(String value) {
    try { return CompetitorCheckpointResultClientResult.fromValue(value); }
    catch (IllegalArgumentException ex) {
      throw new CompetitionResultSubmissionException("Client result must be EARLY, LATE, or ON_TIME.");
    }
  }
  private static CompetitionCheckpointResultSubmissionResponse response(CompetitorCheckpointResultEntity value) {
    return new CompetitionCheckpointResultSubmissionResponse(value.getId(), value.getCheckpoint().getId(),
        value.getStatus().getName(), value.getClientPoints(), value.getServerPoints(), value.getClientVarianceMillis(),
        value.getServerVarianceMillis(), value.getServerExpectedArrivalEpochMillis());
  }
}
