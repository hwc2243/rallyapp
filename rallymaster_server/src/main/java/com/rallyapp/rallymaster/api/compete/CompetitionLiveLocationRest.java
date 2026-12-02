package com.rallyapp.rallymaster.api.compete;

import com.rallyapp.rallymaster.competition.CompetitionAuthenticationException;
import com.rallyapp.rallymaster.competition.CompetitionLiveLocationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/compete/routes")
public class CompetitionLiveLocationRest {
  private final CompetitionLiveLocationService service;
  public CompetitionLiveLocationRest(CompetitionLiveLocationService service) { this.service = service; }
  @PostMapping("/{routeId}/live-location")
  public ResponseEntity<Void> record(@PathVariable Long routeId,
      @RequestHeader(name = "Authorization", required = false) String authorization,
      @RequestBody CompetitionLiveLocationRequest request) {
    try { service.record(routeId, authorization, request); return ResponseEntity.noContent().build(); }
    catch (CompetitionAuthenticationException ex) { return ResponseEntity.status(401).build(); }
    catch (IllegalArgumentException ex) { return ResponseEntity.badRequest().build(); }
  }
}
