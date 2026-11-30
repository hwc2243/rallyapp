package com.rallyapp.rallymaster.api.compete;
import com.rallyapp.rallymaster.competition.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/compete/routes")
public class CompetitionTimeAllowanceSnapshotRest {
  private final CompetitionTimeAllowanceSnapshotService service;
  public CompetitionTimeAllowanceSnapshotRest(CompetitionTimeAllowanceSnapshotService service) { this.service = service; }
  @PutMapping("/{routeId}/time-allowance-snapshot") public ResponseEntity<Void> save(@PathVariable Long routeId, @RequestHeader("Authorization") String authorization, @RequestBody CompetitionTimeAllowanceSnapshotRequest request) {
    try { service.save(routeId, authorization, request); return ResponseEntity.noContent().build(); }
    catch (CompetitionAuthenticationException ex) { return ResponseEntity.status(401).build(); }
    catch (CompetitionResultSubmissionException ex) { return ResponseEntity.badRequest().build(); }
  }
}
