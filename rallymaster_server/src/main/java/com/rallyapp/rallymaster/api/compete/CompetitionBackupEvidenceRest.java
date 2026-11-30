package com.rallyapp.rallymaster.api.compete;

import com.rallyapp.rallymaster.competition.CompetitionAuthenticationException;
import com.rallyapp.rallymaster.competition.CompetitionBackupEvidenceService;
import com.rallyapp.rallymaster.competition.CompetitionResultSubmissionException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/compete/routes")
public class CompetitionBackupEvidenceRest {
  private final CompetitionBackupEvidenceService service;
  public CompetitionBackupEvidenceRest(CompetitionBackupEvidenceService service) { this.service = service; }
  @PostMapping("/{routeId}/backup-evidence")
  public ResponseEntity<Void> submit(@PathVariable Long routeId,
      @RequestHeader("Authorization") String authorization,
      @RequestBody CompetitionBackupEvidenceRequest request) {
    try { service.submit(routeId, authorization, request); return ResponseEntity.noContent().build(); }
    catch (CompetitionAuthenticationException ex) { return ResponseEntity.status(401).build(); }
    catch (CompetitionResultSubmissionException ex) { return ResponseEntity.badRequest().build(); }
  }
}
