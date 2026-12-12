package com.rallyapp.rallymaster.api.external;

import com.rallyapp.rallymaster.competition.CompetitionAlertService;
import com.rallyapp.rallymaster.spring.SessionContext;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Authenticated organizer API for route operational alerts. */
@RestController
@RequestMapping("/api/external/route")
public class ExternalCompetitionAlertRest {
  private final CompetitionAlertService alerts;

  public ExternalCompetitionAlertRest(CompetitionAlertService alerts) { this.alerts = alerts; }

  @GetMapping("/{routeId}/alerts")
  public ResponseEntity<List<CompetitionAlertOrganizerResponse>> list(@PathVariable Long routeId) {
    var organization = SessionContext.getCurrentOrganization();
    if (organization == null || organization.getId() == null) return ResponseEntity.status(403).build();
    return ResponseEntity.ok(alerts.organizerAlerts(organization.getId(), routeId));
  }

  @PostMapping("/{routeId}/alerts")
  public ResponseEntity<CompetitionAlertOrganizerResponse> create(@PathVariable Long routeId,
      @RequestBody CompetitionAlertCreateRequest request) {
    var organization = SessionContext.getCurrentOrganization(); var user = SessionContext.getCurrentUser();
    if (organization == null || organization.getId() == null) return ResponseEntity.status(403).build();
    try {
      return ResponseEntity.ok(alerts.create(organization.getId(), user == null ? null : user.getId(), routeId, request));
    } catch (SecurityException ex) { return ResponseEntity.status(403).build(); }
    catch (IllegalArgumentException ex) { return ResponseEntity.badRequest().build(); }
  }

  @DeleteMapping("/{routeId}/alerts/{alertId}")
  public ResponseEntity<Void> cancel(@PathVariable Long routeId, @PathVariable Long alertId) {
    var organization = SessionContext.getCurrentOrganization(); var user = SessionContext.getCurrentUser();
    if (organization == null || organization.getId() == null) return ResponseEntity.status(403).build();
    try {
      return alerts.cancel(organization.getId(), user == null ? null : user.getId(), routeId, alertId)
          ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    } catch (SecurityException ex) { return ResponseEntity.status(403).build(); }
  }
}
