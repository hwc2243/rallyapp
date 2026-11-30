package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.compete.CompetitionCheckpointResultSubmissionRequest;
import com.rallyapp.rallymaster.api.compete.CompetitionCheckpointResultSubmissionResponse;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.entity.CompetitorTimeAllowanceEntity;
import com.rallyapp.rallymaster.entity.CompetitorTimeAllowanceSnapshotEntity;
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
import com.rallyapp.rallymaster.persistence.CompetitorTimeAllowanceSnapshotPersistence;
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
  private static final long MILLIS_PER_MINUTE = 60_000L;
  private final RoutePersistence routes;
  private final CompetitionDeviceCredentialAuthority credentialAuthority;
  private final CheckpointPersistence checkpoints;
  private final RouteTimingPlanPersistence plans;
  private final RallyConfigurationPersistence configurations;
  private final CompetitorCheckpointResultPersistence results;
  private final CompetitorTimeAllowancePersistence allowances;
  private final CompetitorTimeAllowanceSnapshotPersistence allowanceSnapshots;

  public CompetitionResultSubmissionService(RoutePersistence routes,
      CompetitionDeviceCredentialAuthority credentialAuthority,
      CheckpointPersistence checkpoints, RouteTimingPlanPersistence plans,
      RallyConfigurationPersistence configurations, CompetitorCheckpointResultPersistence results,
      CompetitorTimeAllowancePersistence allowances,
      CompetitorTimeAllowanceSnapshotPersistence allowanceSnapshots) {
    this.routes = routes; this.credentialAuthority = credentialAuthority; this.checkpoints = checkpoints;
    this.plans = plans; this.configurations = configurations; this.results = results;
    this.allowances = allowances;
    this.allowanceSnapshots = allowanceSnapshots;
  }

  @Transactional
  public CompetitionCheckpointResultSubmissionResponse submitResult(Long routeId, String authorization,
      CompetitionCheckpointResultSubmissionRequest request) {
    requireResult(request);
    RouteEntity route = authorizedRoute(routeId, authorization);
    RallyEntryEntity entry = credentialAuthority.authorize(authorization, routeId, true);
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
        ? expectedArrival(plan, route, configuration, checkpoint, entry.getCarNumber(), carInterval)
            + appliedTa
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
    // Lock the primary device's final, editable segment TA only when the
    // target control is crossed. This is what backup evidence later uses.
    CompetitorTimeAllowanceSnapshotEntity snapshot = allowanceSnapshots
        .findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(
            entry.getOrganizationId(), entry.getId(), checkpoint.getId());
    if (snapshot == null) snapshot = new CompetitorTimeAllowanceSnapshotEntity();
    snapshot.setOrganizationId(entry.getOrganizationId());
    snapshot.setRallyEntry(entry); snapshot.setRoute(route); snapshot.setCheckpoint(checkpoint);
    snapshot.setAmountMillis(appliedTa);
    snapshot.setRecordedAt(request.actualArrival().atZone(ZoneOffset.UTC).toLocalDateTime());
    allowanceSnapshots.save(snapshot);
    return response(saved);
  }

  private RouteEntity authorizedRoute(Long routeId, String authorization) {
    credentialAuthority.authorize(authorization, routeId, true);
    RouteEntity route = routes.findById(routeId).orElseThrow(CompetitionAuthenticationException::new);
    if (route.getStatus() != RouteStatus.ACTIVE) throw new CompetitionAuthenticationException();
    return route;
  }
  /**
   * Calculates a competitor's target from the same segment-start rule shown
   * in Compete. A RESTART retains its exact plan arrival; the next segment's
   * individual-car start is rounded only after the restart interval and that
   * car's spacing have both been added.
   */
  private long expectedArrival(
      RouteTimingPlanEntity plan,
      RouteEntity route,
      RallyConfigurationEntity configuration,
      CheckpointEntity target,
      Long carNumber,
      long carInterval) {
    long carOffset = (carNumber == null ? 0L : carNumber) * carInterval;
    long carZeroSegmentStart = plan.getCarZeroStartEpochMillis();
    long competitorSegmentStart = carZeroSegmentStart + carOffset;
    long restartInterval = route.getRestartIntervalMillis() != null
        ? route.getRestartIntervalMillis()
        : configuration.getDefaultRestartIntervalMillis() == null
            ? 0L
            : configuration.getDefaultRestartIntervalMillis();
    List<RouteTimingPointEntity> points = plan.getPoints().stream()
        .filter(point -> point.getRouteItem() != null)
        .sorted(Comparator.comparing(
            point -> point.getRouteItem().getPosition(),
            Comparator.nullsLast(Comparator.naturalOrder())))
        .toList();
    for (RouteTimingPointEntity point : points) {
      if (point.getRouteItem() instanceof CheckpointEntity checkpoint
          && checkpoint.getCheckpointType() == CheckpointCheckpointType.RESTART) {
        Long restartArrival = point.getCarZeroIdealArrivalEpochMillis();
        if (restartArrival != null) {
          long reference = restartArrival + restartInterval;
          carZeroSegmentStart = roundUpToMinute(reference);
          competitorSegmentStart = roundUpToMinute(reference + carOffset);
        }
        continue;
      }
      if (target.getId().equals(point.getRouteItem().getId())) {
        long offset = point.getSegmentOffsetMillis() == null
            ? point.getCarZeroIdealArrivalEpochMillis() - carZeroSegmentStart
            : point.getSegmentOffsetMillis();
        return competitorSegmentStart + offset;
      }
    }
    throw new CompetitionResultSubmissionException("Checkpoint timing is unavailable.");
  }

  private static long roundUpToMinute(long epochMillis) {
    return ((epochMillis + MILLIS_PER_MINUTE - 1) / MILLIS_PER_MINUTE)
        * MILLIS_PER_MINUTE;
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
