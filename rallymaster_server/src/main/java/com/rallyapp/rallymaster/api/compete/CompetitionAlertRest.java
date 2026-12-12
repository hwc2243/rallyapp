package com.rallyapp.rallymaster.api.compete;

import com.rallyapp.rallymaster.competition.CompetitionAlertService;
import com.rallyapp.rallymaster.competition.CompetitionAuthenticationException;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Primary-device polling API for active route alerts. */
@RestController
@RequestMapping("/api/compete/routes")
public class CompetitionAlertRest {
  private final CompetitionAlertService alerts;
  public CompetitionAlertRest(CompetitionAlertService alerts) { this.alerts = alerts; }

  @GetMapping("/{routeId}/alerts")
  public ResponseEntity<List<CompetitionAlertDeviceResponse>> list(@PathVariable Long routeId,
      @RequestHeader(name = "Authorization", required = false) String authorization) {
    try { return ResponseEntity.ok(alerts.forDevice(routeId, authorization)); }
    catch (CompetitionAuthenticationException ex) { return ResponseEntity.status(401).build(); }
  }

  @PostMapping("/{routeId}/alerts/{alertId}/acknowledge")
  public ResponseEntity<Void> acknowledge(@PathVariable Long routeId, @PathVariable Long alertId,
      @RequestHeader(name = "Authorization", required = false) String authorization) {
    try { return alerts.acknowledge(routeId, authorization, alertId)
        ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build(); }
    catch (CompetitionAuthenticationException ex) { return ResponseEntity.status(401).build(); }
  }
}
