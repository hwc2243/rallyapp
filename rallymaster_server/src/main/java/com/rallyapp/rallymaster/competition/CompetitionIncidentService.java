package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.compete.CompetitionSosRequest;
import com.rallyapp.rallymaster.entity.CompetitionIncidentEntity;
import com.rallyapp.rallymaster.model.CompetitionIncidentIncidentType;
import com.rallyapp.rallymaster.model.CompetitionIncidentStatus;
import com.rallyapp.rallymaster.persistence.CompetitionIncidentPersistence;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Stores and manages durable competitor assistance incidents. */
@Service
public class CompetitionIncidentService {
  private final CompetitionDeviceCredentialAuthority credentials;
  private final CompetitionIncidentPersistence incidents;

  public CompetitionIncidentService(CompetitionDeviceCredentialAuthority credentials,
      CompetitionIncidentPersistence incidents) {
    this.credentials = credentials;
    this.incidents = incidents;
  }

  @Transactional
  public void requestSos(Long routeId, String authorization, CompetitionSosRequest request) {
    if (request == null || request.incidentId() == null || request.incidentId().isBlank()
        || !valid(request.latitude(), -90, 90) || !valid(request.longitude(), -180, 180)) {
      throw new IllegalArgumentException("An SOS identifier and valid location are required.");
    }
    var entry = credentials.authorize(authorization, routeId, true);
    CompetitionIncidentEntity incident = incidents
        .findFirstByOrganizationIdAndRallyEntryIdAndIncidentId(
            entry.getOrganizationId(), entry.getId(), request.incidentId());
    if (incident != null) return; // offline retry of the same request

    incident = new CompetitionIncidentEntity();
    incident.setOrganizationId(entry.getOrganizationId());
    incident.setRallyEntry(entry);
    incident.setRoute(entry.getRoute());
    incident.setIncidentId(request.incidentId());
    incident.setIncidentType(CompetitionIncidentIncidentType.SOS);
    incident.setStatus(CompetitionIncidentStatus.ACTIVE);
    incident.setOccurredAt(LocalDateTime.ofInstant(
        Instant.ofEpochMilli(request.occurredAtEpochMillis()), ZoneOffset.UTC));
    incident.setMessage(normalizeMessage(request.message()));
    incident.setLatitude(request.latitude());
    incident.setLongitude(request.longitude());
    incidents.save(incident);
  }

  @Transactional
  public boolean acknowledge(Long organizationId, Long routeId, Long incidentId) {
    if (organizationId == null || routeId == null || incidentId == null) return false;
    CompetitionIncidentEntity incident = incidents.findById(incidentId).orElse(null);
    if (incident == null || !organizationId.equals(incident.getOrganizationId())
        || incident.getRoute() == null || !routeId.equals(incident.getRoute().getId())) return false;
    if (incident.getStatus() == CompetitionIncidentStatus.ACTIVE) {
      incident.setStatus(CompetitionIncidentStatus.ACKNOWLEDGED);
      incident.setAcknowledgedAt(LocalDateTime.now(ZoneOffset.UTC));
      incidents.save(incident);
    }
    return true;
  }

  private static boolean valid(double value, double min, double max) {
    return Double.isFinite(value) && value >= min && value <= max;
  }

  private static String normalizeMessage(String message) {
    if (message == null) return null;
    String normalized = message.trim();
    return normalized.isEmpty() ? null : normalized.substring(0, Math.min(normalized.length(), 500));
  }
}
