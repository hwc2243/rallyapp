package com.rallyapp.rallymaster.api.external;
import com.rallyapp.rallymaster.entity.CompetitorLiveLocationEntity;
import com.rallyapp.rallymaster.persistence.CompetitorLiveLocationPersistence;
import com.rallyapp.rallymaster.competition.CompetitionResultsViewService;
import com.rallyapp.rallymaster.spring.SessionContext;
import java.time.ZoneOffset; import java.util.List;
import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/external/route")
public class ExternalLiveViewRest {
  private final CompetitorLiveLocationPersistence locations; private final CompetitionResultsViewService results;
  public ExternalLiveViewRest(CompetitorLiveLocationPersistence locations, CompetitionResultsViewService results) { this.locations = locations; this.results = results; }
  @GetMapping("/{routeId}/live-view")
  public ResponseEntity<List<LiveViewCompetitorResponse>> view(@PathVariable Long routeId) {
    var org = SessionContext.getCurrentOrganization(); if (org == null || org.getId() == null) return ResponseEntity.status(403).build();
    var summaries = results.viewForRoute(routeId).competitors(); var values = locations.findByOrganizationId(org.getId()).stream()
      .filter(v -> v.getRoute() != null && routeId.equals(v.getRoute().getId()))
      .map(v -> response(v, summaries.stream().filter(r -> r.carNumber().equals(v.getRallyEntry().getCarNumber())).findFirst().orElse(null))).toList(); return ResponseEntity.ok(values);
  }
  private static LiveViewCompetitorResponse response(CompetitorLiveLocationEntity v, CompetitionResultCompetitorResponse r) {
    var e=v.getRallyEntry(); return new LiveViewCompetitorResponse(e==null?null:e.getCarNumber(), e==null?null:e.getDriverLastName(), e==null?null:e.getNavigatorLastName(),
      v.getRecordedAt()==null?null:v.getRecordedAt().toInstant(ZoneOffset.UTC).toEpochMilli(), v.getLatitude(),v.getLongitude(),v.getHeading(),v.getSpeed(),v.getAccuracy(), r == null ? 0 : r.provisionalTotalScore(), r == null ? 0 : r.officialTotalScore(), r == null || r.checkpointResults().isEmpty() ? null : r.checkpointResults().getLast().status(), r == null ? List.of() : r.checkpointResults().stream().map(x -> "CP " + x.checkpointNumber()).toList()); }
}
