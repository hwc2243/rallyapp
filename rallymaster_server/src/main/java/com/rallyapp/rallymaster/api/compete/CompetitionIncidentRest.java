package com.rallyapp.rallymaster.api.compete;

import com.rallyapp.rallymaster.competition.CompetitionAuthenticationException;
import com.rallyapp.rallymaster.competition.CompetitionIncidentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.ZoneOffset;
import java.util.List;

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
  @GetMapping("/{routeId}/sos")
  public ResponseEntity<List<CompetitionIncidentStatusResponse>> status(@PathVariable Long routeId, @RequestHeader(name="Authorization",required=false) String authorization) { try { return ResponseEntity.ok(service.statusForDevice(routeId,authorization).stream().map(i->new CompetitionIncidentStatusResponse(i.getId(),i.getStatus().name(),i.getAcknowledgementMessage(),i.getResolutionMessage(),i.getAcknowledgedAt()==null?null:i.getAcknowledgedAt().toInstant(ZoneOffset.UTC).toEpochMilli(),i.getResolvedAt()==null?null:i.getResolvedAt().toInstant(ZoneOffset.UTC).toEpochMilli(),i.getCompetitorConfirmedAt()==null?null:i.getCompetitorConfirmedAt().toInstant(ZoneOffset.UTC).toEpochMilli())).toList()); } catch(CompetitionAuthenticationException ex){return ResponseEntity.status(401).build();}}
  @PostMapping("/{routeId}/sos/{incidentId}/confirm")
  public ResponseEntity<Void> confirm(@PathVariable Long routeId,@PathVariable Long incidentId,@RequestHeader(name="Authorization",required=false) String authorization){try{return service.confirm(routeId,authorization,incidentId)?ResponseEntity.noContent().build():ResponseEntity.notFound().build();}catch(CompetitionAuthenticationException ex){return ResponseEntity.status(401).build();}}
}
