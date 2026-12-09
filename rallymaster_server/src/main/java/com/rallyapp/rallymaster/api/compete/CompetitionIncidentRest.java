package com.rallyapp.rallymaster.api.compete;

import com.rallyapp.rallymaster.competition.CompetitionAuthenticationException;
import com.rallyapp.rallymaster.competition.CompetitionIncidentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/compete/routes")
public class CompetitionIncidentRest {
  private final CompetitionIncidentService service;
  public CompetitionIncidentRest(CompetitionIncidentService service) { this.service = service; }

  @PostMapping("/{routeId}/sos")
  public ResponseEntity<Void> requestSos(@PathVariable Long routeId,
      @RequestHeader(name = "Authorization", required = false) String authorization,
      @RequestBody CompetitionSosRequest request) {
    try {
      service.requestSos(routeId, authorization, request);
      return ResponseEntity.noContent().build();
    } catch (CompetitionAuthenticationException ex) {
      return ResponseEntity.status(401).build();
    } catch (IllegalArgumentException ex) {
      return ResponseEntity.badRequest().build();
    }
  }
}
