package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.compete.CompetitionSosRequest;
import com.rallyapp.rallymaster.entity.CompetitionIncidentEntity;
import com.rallyapp.rallymaster.entity.OrganizationMembershipEntity;
import com.rallyapp.rallymaster.model.CompetitionIncidentIncidentType;
import com.rallyapp.rallymaster.model.CompetitionIncidentStatus;
import com.rallyapp.rallymaster.model.OrganizationMembershipRole;
import com.rallyapp.rallymaster.persistence.CompetitionIncidentPersistence;
import com.rallyapp.rallymaster.persistence.OrganizationMembershipPersistence;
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
  private final OrganizationMembershipPersistence memberships;

  public CompetitionIncidentService(CompetitionDeviceCredentialAuthority credentials,
      CompetitionIncidentPersistence incidents,
      OrganizationMembershipPersistence memberships) {
    this.credentials = credentials;
    this.incidents = incidents;
    this.memberships = memberships;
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
    boolean alreadyActive = incidents.findByOrganizationIdAndRoute_Id(entry.getOrganizationId(), routeId).stream()
        .anyMatch(value -> value.getRallyEntry() != null && entry.getId().equals(value.getRallyEntry().getId())
            && value.getStatus() == CompetitionIncidentStatus.ACTIVE);
    if (alreadyActive) return; // coalesce repeated SOS presses for one team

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
  public boolean acknowledge(Long organizationId, Long userId, String firstName, String lastName,
      Long routeId, Long incidentId) {
    requireOrganizerRole(organizationId, userId);
    if (organizationId == null || routeId == null || incidentId == null) return false;
    CompetitionIncidentEntity incident = incidents.findById(incidentId).orElse(null);
    if (incident == null || !organizationId.equals(incident.getOrganizationId())
        || incident.getRoute() == null || !routeId.equals(incident.getRoute().getId())) return false;
    if (incident.getStatus() == CompetitionIncidentStatus.ACTIVE) {
      incident.setStatus(CompetitionIncidentStatus.ACKNOWLEDGED);
      incident.setAcknowledgedAt(LocalDateTime.now(ZoneOffset.UTC));
      incident.setAcknowledgedByUserId(userId);
      incident.setAcknowledgementMessage("SOS acknowledged by " + displayName(firstName, lastName));
      incidents.save(incident);
    }
    return true;
  }

  @Transactional
  public boolean resolve(Long organizationId, Long userId, Long routeId, Long incidentId, String response) {
    requireOrganizerRole(organizationId, userId);
    String resolution = normalizeMessage(response);
    if (resolution == null) throw new IllegalArgumentException("A resolution note is required.");
    CompetitionIncidentEntity incident = incidents.findById(incidentId).orElse(null);
    if (incident == null || !organizationId.equals(incident.getOrganizationId()) || incident.getRoute() == null || !routeId.equals(incident.getRoute().getId())) return false;
    if (incident.getStatus() != CompetitionIncidentStatus.ACKNOWLEDGED) {
      throw new IllegalStateException("An SOS must be acknowledged before it can be resolved.");
    }
    incident.setStatus(CompetitionIncidentStatus.RESOLVED); incident.setResolvedAt(LocalDateTime.now(ZoneOffset.UTC));
    incident.setResolvedByUserId(userId); incident.setResolutionMessage(resolution);
    // A resolution is a new competitor-facing state and must be confirmed separately.
    incident.setCompetitorConfirmedAt(null);
    incidents.save(incident); return true;
  }

  @Transactional(readOnly = true)
  public java.util.List<CompetitionIncidentEntity> statusForDevice(Long routeId, String authorization) {
    var entry = credentials.authorize(authorization, routeId, true);
    return incidents.findByOrganizationIdAndRoute_Id(entry.getOrganizationId(), routeId).stream()
        .filter(value -> value.getRallyEntry() != null && entry.getId().equals(value.getRallyEntry().getId())).toList();
  }

  @Transactional
  public boolean confirm(Long routeId, String authorization, Long incidentId) {
    var entry = credentials.authorize(authorization, routeId, true);
    var incident = incidents.findById(incidentId).orElse(null);
    if (incident == null || incident.getRallyEntry() == null || !entry.getId().equals(incident.getRallyEntry().getId())
        || (incident.getStatus() != CompetitionIncidentStatus.ACKNOWLEDGED
            && incident.getStatus() != CompetitionIncidentStatus.RESOLVED)) return false;
    incident.setCompetitorConfirmedAt(LocalDateTime.now(ZoneOffset.UTC)); incidents.save(incident); return true;
  }

  private static boolean valid(double value, double min, double max) {
    return Double.isFinite(value) && value >= min && value <= max;
  }

  private static String normalizeMessage(String message) {
    if (message == null) return null;
    String normalized = message.trim();
    return normalized.isEmpty() ? null : normalized.substring(0, Math.min(normalized.length(), 500));
  }

  @Transactional(readOnly = true)
  public java.util.List<CompetitionIncidentEntity> incidentsForRoute(Long organizationId, Long routeId) {
    return incidents.findByOrganizationIdAndRoute_Id(organizationId, routeId);
  }

  private void requireOrganizerRole(Long organizationId, Long userId) {
    if (organizationId == null || userId == null) throw new SecurityException("An organizer session is required.");
    OrganizationMembershipEntity membership = memberships.findFirstByOrganizationIdAndUserId(organizationId, userId);
    if (membership == null || (membership.getRole() != OrganizationMembershipRole.ADMIN
        && membership.getRole() != OrganizationMembershipRole.RALLYMASTER)) {
      throw new SecurityException("Only an administrator or RallyMaster can manage SOS incidents.");
    }
  }

  private static String displayName(String firstName, String lastName) {
    String name = ((firstName == null ? "" : firstName.trim()) + " "
        + (lastName == null ? "" : lastName.trim())).trim();
    return name.isEmpty() ? "the RallyMaster" : name;
  }
}
