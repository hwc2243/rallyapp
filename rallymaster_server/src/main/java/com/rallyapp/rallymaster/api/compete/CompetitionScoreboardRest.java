package com.rallyapp.rallymaster.api.compete;

import com.rallyapp.rallymaster.api.scoreboard.CompetitionScoreboardResponse;
import com.rallyapp.rallymaster.competition.CompetitionAuthenticationException;
import com.rallyapp.rallymaster.competition.CompetitionScoreboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("competeCompetitionScoreboardRest")
@RequestMapping("/api/compete/routes")
public class CompetitionScoreboardRest {
  private final CompetitionScoreboardService scoreboard;
  public CompetitionScoreboardRest(CompetitionScoreboardService scoreboard) { this.scoreboard = scoreboard; }

  @GetMapping("/{routeId}/scoreboard")
  public ResponseEntity<CompetitionScoreboardResponse> view(@PathVariable Long routeId,
      @RequestHeader(name = "Authorization", required = false) String authorization) {
    try { return ResponseEntity.ok(scoreboard.competitorView(routeId, authorization));
    } catch (CompetitionAuthenticationException ex) { return ResponseEntity.status(401).build(); }
  }
}
