package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.compete.CompetitionCheckpointResponse;
import com.rallyapp.rallymaster.api.compete.CompetitionRoutePackageResponse;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.RallyConfigurationEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.entity.RouteTimingPlanEntity;
import com.rallyapp.rallymaster.entity.RouteTimingPointEntity;
import com.rallyapp.rallymaster.model.CheckpointCheckpointType;
import com.rallyapp.rallymaster.model.RouteStatus;
import com.rallyapp.rallymaster.persistence.CheckpointPersistence;
import com.rallyapp.rallymaster.persistence.RallyConfigurationPersistence;
import com.rallyapp.rallymaster.persistence.RallyEntryPersistence;
import com.rallyapp.rallymaster.persistence.RoutePersistence;
import com.rallyapp.rallymaster.persistence.RouteTimingPlanPersistence;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Supplies the selected route's checkpoint plan to its registered primary device. */
@Service
public class CompetitionCheckpointDownloadService {
  private final CheckpointPersistence checkpointPersistence;
  private final RallyEntryPersistence rallyEntryPersistence;
  private final RoutePersistence routePersistence;
  private final RallyConfigurationPersistence rallyConfigurationPersistence;
  private final RouteTimingPlanPersistence routeTimingPlanPersistence;

  public CompetitionCheckpointDownloadService(
      CheckpointPersistence checkpointPersistence,
      RallyEntryPersistence rallyEntryPersistence,
      RoutePersistence routePersistence,
      RallyConfigurationPersistence rallyConfigurationPersistence,
      RouteTimingPlanPersistence routeTimingPlanPersistence) {
    this.checkpointPersistence = checkpointPersistence;
    this.rallyEntryPersistence = rallyEntryPersistence;
    this.routePersistence = routePersistence;
    this.rallyConfigurationPersistence = rallyConfigurationPersistence;
    this.routeTimingPlanPersistence = routeTimingPlanPersistence;
  }

  @Transactional(readOnly = true)
  public List<CompetitionCheckpointResponse> download(Long routeId, String deviceId) {
    if (routeId == null || deviceId == null || deviceId.isBlank()) {
      throw new CompetitionAuthenticationException();
    }
    RouteEntity route = routePersistence.findById(routeId)
        .orElseThrow(CompetitionAuthenticationException::new);
    if (route.getStatus() != RouteStatus.ACTIVE || registeredEntry(routeId, deviceId) == null) {
      throw new CompetitionAuthenticationException();
    }
    return checkpointPersistence.findAllForRoute(routeId).stream()
        .sorted(Comparator.comparing(CheckpointEntity::getPosition,
            Comparator.nullsLast(Comparator.naturalOrder())))
        .map(checkpoint -> toResponse(checkpoint, Map.of(), Map.of()))
        .toList();
  }

  /** Supplies the complete offline scoring configuration for a route. */
  @Transactional(readOnly = true)
  public CompetitionRoutePackageResponse downloadPackage(Long routeId, String deviceId) {
    RouteEntity route = authorizedActiveRoute(routeId, deviceId);
    RallyConfigurationEntity configuration = rallyConfigurationPersistence
        .findFirstByRally_Id(route.getRally().getId());
    RouteTimingPlanEntity plan = routeTimingPlanPersistence
        .findFirstByOrganizationIdAndRouteId(route.getOrganizationId(), routeId);
    if (configuration == null || plan == null) {
      throw new CompetitionAuthenticationException();
    }

    List<RouteTimingPointEntity> orderedPoints = plan.getPoints().stream()
        .filter(point -> point.getRouteItem() != null && point.getRouteItem().getId() != null)
        .sorted(Comparator.comparing(
            point -> point.getRouteItem().getPosition(),
            Comparator.nullsLast(Comparator.naturalOrder())))
        .toList();
    Map<Long, RouteTimingPointEntity> timingPoints = orderedPoints.stream()
        .collect(java.util.stream.Collectors.toMap(
            point -> point.getRouteItem().getId(), point -> point));
    Map<Long, Long> restartNextSegmentStarts = nextSegmentStarts(orderedPoints);
    List<CompetitionCheckpointResponse> checkpoints = checkpointPersistence.findAllForRoute(routeId)
        .stream()
        .sorted(Comparator.comparing(CheckpointEntity::getPosition,
            Comparator.nullsLast(Comparator.naturalOrder())))
        .map(checkpoint -> toResponse(checkpoint, timingPoints, restartNextSegmentStarts))
        .toList();

    return new CompetitionRoutePackageResponse(
        route.getId(),
        route.getRally().getId(),
        plan.getVersion(),
        plan.getCarZeroStartEpochMillis(),
        route.getTimeZone(),
        plan.getDistanceUnit() == null ? null : plan.getDistanceUnit().getName(),
        plan.getScoringUnit() == null ? null : plan.getScoringUnit().getName(),
        configuration.getCarStartIntervalMillis(),
        route.getMaximumCheckpointScore() == null
            ? configuration.getMaximumCheckpointScore() : route.getMaximumCheckpointScore(),
        route.getDefaultSpeed(),
        configuration.getCheckpointAcquisitionRadiusMeters(),
        checkpoints);
  }

  private RouteEntity authorizedActiveRoute(Long routeId, String deviceId) {
    if (routeId == null || deviceId == null || deviceId.isBlank()) {
      throw new CompetitionAuthenticationException();
    }
    RouteEntity route = routePersistence.findById(routeId)
        .orElseThrow(CompetitionAuthenticationException::new);
    if (route.getStatus() != RouteStatus.ACTIVE || registeredEntry(routeId, deviceId) == null) {
      throw new CompetitionAuthenticationException();
    }
    return route;
  }

  private RallyEntryEntity registeredEntry(Long routeId, String deviceId) {
    RallyEntryEntity entry = rallyEntryPersistence.findFirstByRouteAndPrimaryDeviceId(routeId, deviceId);
    return entry != null ? entry
        : rallyEntryPersistence.findFirstByRouteAndBackupDeviceId(routeId, deviceId);
  }

  private CompetitionCheckpointResponse toResponse(
      CheckpointEntity checkpoint,
      Map<Long, RouteTimingPointEntity> timingPoints,
      Map<Long, Long> restartNextSegmentStarts) {
    RouteTimingPointEntity timingPoint = timingPoints.get(checkpoint.getId());
    return new CompetitionCheckpointResponse(
        checkpoint.getId(),
        checkpoint.getCheckpointNumber(),
        checkpoint.getPosition(),
        timingPoint == null ? null : timingPoint.getSegmentNumber(),
        checkpoint.getCheckpointType() == null ? null : checkpoint.getCheckpointType().getName(),
        checkpoint.getName(),
        checkpoint.getLatitude(),
        checkpoint.getLongitude(),
        checkpoint.getHeading(),
        checkpoint.getDistance(),
        checkpoint.getNotes(),
        timingPoint == null ? null : timingPoint.getCarZeroIdealArrivalEpochMillis(),
        restartNextSegmentStarts.get(checkpoint.getId()));
  }

  /** Publishes the distinct car-zero start time for the segment after each restart. */
  private Map<Long, Long> nextSegmentStarts(List<RouteTimingPointEntity> points) {
    Map<Long, Long> starts = new HashMap<>();
    for (int index = 0; index < points.size(); index++) {
      RouteTimingPointEntity restartPoint = points.get(index);
      if (!(restartPoint.getRouteItem() instanceof CheckpointEntity checkpoint)
          || checkpoint.getCheckpointType() != CheckpointCheckpointType.RESTART) {
        continue;
      }
      for (int following = index + 1; following < points.size(); following++) {
        RouteTimingPointEntity next = points.get(following);
        if (next.getSegmentNumber() != null && restartPoint.getSegmentNumber() != null
            && next.getSegmentNumber() > restartPoint.getSegmentNumber()) {
          starts.put(checkpoint.getId(), next.getCarZeroSegmentStartEpochMillis());
          break;
        }
      }
    }
    return starts;
  }
}
