package com.rallyapp.rallymaster.api.external;

import com.rallyapp.rallymaster.api.scoreboard.CompetitionScoreboardResponse;
import com.rallyapp.rallymaster.competition.CompetitionScoreboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Organizer-only live scoreboard. */
@RestController("externalCompetitionScoreboardRest")
@RequestMapping("/api/external/route")
public class CompetitionScoreboardRest {
  private final CompetitionScoreboardService scoreboard;
  public CompetitionScoreboardRest(CompetitionScoreboardService scoreboard) { this.scoreboard = scoreboard; }

  @GetMapping("/{routeId}/scoreboard")
  public ResponseEntity<CompetitionScoreboardResponse> view(@PathVariable Long routeId) {
    return ResponseEntity.ok(scoreboard.organizerView(routeId));
  }
}
