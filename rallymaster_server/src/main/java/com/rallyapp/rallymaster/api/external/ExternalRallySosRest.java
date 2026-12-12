package com.rallyapp.rallymaster.api.external;

import com.rallyapp.rallymaster.model.CompetitionIncidentStatus;
import com.rallyapp.rallymaster.persistence.CompetitionIncidentPersistence;
import com.rallyapp.rallymaster.spring.SessionContext;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Active organizer SOS alerts across every route in one rally. */
@RestController
@RequestMapping("/api/external/rally")
public class ExternalRallySosRest {
  private final CompetitionIncidentPersistence incidents;

  public ExternalRallySosRest(CompetitionIncidentPersistence incidents) {
    this.incidents = incidents;
  }

  @GetMapping("/{rallyId}/sos")
  @Transactional(readOnly = true)
  public ResponseEntity<List<ActiveSosResponse>> active(@PathVariable Long rallyId) {
    var organization = SessionContext.getCurrentOrganization();
    if (organization == null || organization.getId() == null) {
      return ResponseEntity.status(403).build();
    }
    var values = incidents.findByOrganizationIdAndRoute_Rally_Id(organization.getId(), rallyId)
        .stream()
        .filter(incident -> incident.getStatus() == CompetitionIncidentStatus.ACTIVE)
        .map(incident -> {
          var entry = incident.getRallyEntry();
          var route = incident.getRoute();
          return new ActiveSosResponse(
              incident.getId(), route == null ? null : route.getId(),
              route == null ? null : route.getName(),
              entry == null ? null : entry.getCarNumber(),
              entry == null ? null : entry.getDriverLastName(),
              entry == null ? null : entry.getNavigatorLastName(),
              incident.getOccurredAt() == null ? null
                  : incident.getOccurredAt().toInstant(ZoneOffset.UTC).toEpochMilli(),
              incident.getMessage(), incident.getLatitude(), incident.getLongitude());
        })
        .toList();
    return ResponseEntity.ok(values);
  }
}
