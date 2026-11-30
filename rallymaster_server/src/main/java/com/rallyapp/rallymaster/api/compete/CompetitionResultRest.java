package com.rallyapp.rallymaster.api.compete;

import com.rallyapp.rallymaster.competition.CompetitionAuthenticationException;
import com.rallyapp.rallymaster.competition.CompetitionResultSubmissionException;
import com.rallyapp.rallymaster.competition.CompetitionResultSubmissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Device-authenticated submission of official scoring inputs and TA events. */
@RestController
@RequestMapping("/api/compete/routes")
public class CompetitionResultRest {
  private static final String AUTHORIZATION_HEADER = "Authorization";
  private final CompetitionResultSubmissionService service;
  public CompetitionResultRest(CompetitionResultSubmissionService service) { this.service = service; }

  @PostMapping("/{routeId}/results")
  public ResponseEntity<CompetitionCheckpointResultSubmissionResponse> submitResult(@PathVariable Long routeId,
      @RequestHeader(name = AUTHORIZATION_HEADER, required = false) String authorization,
      @RequestBody CompetitionCheckpointResultSubmissionRequest request) {
    try { return ResponseEntity.ok(service.submitResult(routeId, authorization, request));
    } catch (CompetitionAuthenticationException ex) { return ResponseEntity.status(401).build();
    } catch (CompetitionResultSubmissionException ex) { return ResponseEntity.badRequest().build(); }
  }

}
