package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.external.CheckpointTelemetryViewResponse;
import com.rallyapp.rallymaster.api.external.CompetitorTelemetryRecordResponse;
import com.rallyapp.rallymaster.api.external.CompetitorTelemetrySampleResponse;
import com.rallyapp.rallymaster.api.external.CompetitorTelemetryViewResponse;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.CompetitorTelemetryDataEntity;
import com.rallyapp.rallymaster.entity.CompetitorTelemetryEntity;
import com.rallyapp.rallymaster.entity.RallyConfigurationEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.persistence.CompetitorTelemetryPersistence;
import com.rallyapp.rallymaster.persistence.RallyConfigurationPersistence;
import com.rallyapp.rallymaster.persistence.RallyEntryPersistence;
import com.rallyapp.rallymaster.persistence.RoutePersistence;
import com.rallyapp.rallymaster.spring.SessionContext;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reads diagnostic telemetry without exposing it outside the selected organization. */
@Service
public class CompetitorTelemetryViewService {
  private final RoutePersistence routePersistence;
  private final RallyEntryPersistence rallyEntryPersistence;
  private final CompetitorTelemetryPersistence telemetryPersistence;
  private final RallyConfigurationPersistence configurationPersistence;

  public CompetitorTelemetryViewService(RoutePersistence routePersistence,
      RallyEntryPersistence rallyEntryPersistence,
      CompetitorTelemetryPersistence telemetryPersistence,
      RallyConfigurationPersistence configurationPersistence) {
    this.routePersistence = routePersistence;
    this.rallyEntryPersistence = rallyEntryPersistence;
    this.telemetryPersistence = telemetryPersistence;
    this.configurationPersistence = configurationPersistence;
  }

  @Transactional(readOnly = true)
  public CompetitorTelemetryViewResponse viewForRoute(Long routeId, Long entryId) {
    Long organizationId = currentOrganizationId();
    RouteEntity route = routePersistence.findById(routeId)
        .orElseThrow(() -> new NoSuchElementException("Route was not found."));
    if (!organizationId.equals(route.getOrganizationId())) {
      throw new AccessDeniedException("The selected route belongs to another organization.");
    }
    RallyEntryEntity entry = rallyEntryPersistence.findById(entryId)
        .orElseThrow(() -> new NoSuchElementException("Competitor entry was not found."));
    if (!organizationId.equals(entry.getOrganizationId()) || entry.getRoute() == null
        || !routeId.equals(entry.getRoute().getId())) {
      throw new NoSuchElementException("Competitor entry was not found.");
    }
    RallyConfigurationEntity configuration = configurationPersistence
        .findFirstByOrganizationIdAndRallyId(organizationId, route.getRally().getId());
    List<CheckpointTelemetryViewResponse> checkpoints = route.getItems().stream()
        .filter(CheckpointEntity.class::isInstance)
        .map(CheckpointEntity.class::cast)
        .sorted(Comparator.comparing(CheckpointEntity::getCheckpointNumber,
            Comparator.nullsLast(Comparator.naturalOrder())))
        .map(this::checkpoint)
        .toList();
    List<CompetitorTelemetryRecordResponse> telemetry = telemetryPersistence
        .findForTelemetryView(organizationId, entryId, routeId).stream()
        .map(this::telemetry)
        .toList();
    return new CompetitorTelemetryViewResponse(entryId, entry.getCarNumber(),
        configuration == null || configuration.getCheckpointAcquisitionRadiusMeters() == null
            ? 150.0 : configuration.getCheckpointAcquisitionRadiusMeters(),
        checkpoints, telemetry);
  }

  private CheckpointTelemetryViewResponse checkpoint(CheckpointEntity checkpoint) {
    return new CheckpointTelemetryViewResponse(checkpoint.getId(), checkpoint.getCheckpointNumber(),
        checkpoint.getCheckpointType() == null ? null : checkpoint.getCheckpointType().name(),
        checkpoint.getName(), checkpoint.getLatitude(), checkpoint.getLongitude(), checkpoint.getHeading());
  }

  private CompetitorTelemetryRecordResponse telemetry(CompetitorTelemetryEntity telemetry) {
    return new CompetitorTelemetryRecordResponse(telemetry.getCheckpoint().getId(),
        telemetry.getOccurredAt() == null ? null : telemetry.getOccurredAt().atOffset(ZoneOffset.UTC).toString(),
        telemetry.getInterceptLatitude(), telemetry.getInterceptLongitude(), telemetry.getInterceptHeading(),
        telemetry.getInterceptSpeed(), telemetry.getInterceptAccuracy(), telemetry.getClosestDistanceMeters(),
        telemetry.getData().stream().sorted(Comparator.comparing(CompetitorTelemetryDataEntity::getCapturedAt))
            .map(sample -> new CompetitorTelemetrySampleResponse(sample.getLatitude(), sample.getLongitude(),
                sample.getHeading(), sample.getSpeed(), sample.getAccuracy(),
                sample.getCapturedAt() == null ? null : sample.getCapturedAt().atOffset(ZoneOffset.UTC).toString()))
            .toList());
  }

  private static Long currentOrganizationId() {
    if (SessionContext.getCurrentOrganization() == null
        || SessionContext.getCurrentOrganization().getId() == null) {
      throw new AccessDeniedException("An organization context is required.");
    }
    return SessionContext.getCurrentOrganization().getId();
  }
}
