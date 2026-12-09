package com.rallyapp.rallymaster.api.external;
import com.rallyapp.rallymaster.entity.CompetitorLiveLocationEntity;
import com.rallyapp.rallymaster.model.CompetitionIncidentStatus;
import com.rallyapp.rallymaster.persistence.CompetitionIncidentPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorLiveLocationPersistence;
import com.rallyapp.rallymaster.competition.CompetitionResultsViewService;
import com.rallyapp.rallymaster.competition.CompetitionIncidentService;
import com.rallyapp.rallymaster.spring.SessionContext;
import java.time.ZoneOffset; import java.util.ArrayList; import java.util.List; import java.util.Map; import java.util.Set; import java.util.function.Function; import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/external/route")
public class ExternalLiveViewRest {
  private final CompetitorLiveLocationPersistence locations; private final CompetitionResultsViewService results; private final CompetitionIncidentPersistence incidents; private final CompetitionIncidentService incidentService;
  public ExternalLiveViewRest(CompetitorLiveLocationPersistence locations, CompetitionResultsViewService results, CompetitionIncidentPersistence incidents, CompetitionIncidentService incidentService) { this.locations = locations; this.results = results; this.incidents = incidents; this.incidentService = incidentService; }
  @GetMapping("/{routeId}/live-view")
  public ResponseEntity<List<LiveViewCompetitorResponse>> view(@PathVariable Long routeId) {
    var org = SessionContext.getCurrentOrganization(); if (org == null || org.getId() == null) return ResponseEntity.status(403).build();
    var summaries = results.viewForRoute(routeId).competitors();
    Map<Long, com.rallyapp.rallymaster.entity.CompetitionIncidentEntity> activeSos = incidents.findByOrganizationIdAndRoute_Id(org.getId(), routeId).stream()
      .filter(i -> i.getStatus() == CompetitionIncidentStatus.ACTIVE && i.getRallyEntry() != null && i.getRallyEntry().getId() != null)
      .collect(Collectors.toMap(i -> i.getRallyEntry().getId(), Function.identity(), (first, ignored) -> first));
    var values = new ArrayList<>(locations.findByOrganizationId(org.getId()).stream()
      .filter(v -> v.getRoute() != null && routeId.equals(v.getRoute().getId()))
      .map(v -> response(v, summaries.stream().filter(r -> r.carNumber().equals(v.getRallyEntry().getCarNumber())).findFirst().orElse(null), activeSos.get(v.getRallyEntry().getId()))).toList());
    Set<Long> includedEntryIds = values.stream().map(LiveViewCompetitorResponse::carNumber).collect(Collectors.toSet());
    activeSos.values().stream().filter(sos -> sos.getRallyEntry() != null && !includedEntryIds.contains(sos.getRallyEntry().getCarNumber()))
      .forEach(sos -> values.add(response(sos, summaries.stream().filter(r -> r.carNumber().equals(sos.getRallyEntry().getCarNumber())).findFirst().orElse(null))));
    return ResponseEntity.ok(values);
  }
  @PostMapping("/{routeId}/incidents/{incidentId}/acknowledge")
  public ResponseEntity<Void> acknowledge(@PathVariable Long routeId, @PathVariable Long incidentId) {
    var org = SessionContext.getCurrentOrganization();
    if (org == null || org.getId() == null) return ResponseEntity.status(403).build();
    return incidentService.acknowledge(org.getId(), routeId, incidentId)
      ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
  private static LiveViewCompetitorResponse response(CompetitorLiveLocationEntity v, CompetitionResultCompetitorResponse r, com.rallyapp.rallymaster.entity.CompetitionIncidentEntity sos) {
    var e=v.getRallyEntry(); return new LiveViewCompetitorResponse(e==null?null:e.getCarNumber(), e==null?null:e.getDriverLastName(), e==null?null:e.getNavigatorLastName(),
      v.getRecordedAt()==null?null:v.getRecordedAt().toInstant(ZoneOffset.UTC).toEpochMilli(), v.getLatitude(),v.getLongitude(),v.getHeading(),v.getSpeed(),v.getAccuracy(), r == null ? 0 : r.provisionalTotalScore(), r == null ? 0 : r.officialTotalScore(), r == null || r.checkpointResults().isEmpty() ? null : r.checkpointResults().getLast().status(), r == null ? List.of() : r.checkpointResults().stream().map(x -> "CP " + x.checkpointNumber()).toList(), sos == null ? null : sos.getId(), sos == null ? null : sos.getMessage(), sos == null || sos.getOccurredAt() == null ? null : sos.getOccurredAt().toInstant(ZoneOffset.UTC).toEpochMilli()); }
  private static LiveViewCompetitorResponse response(com.rallyapp.rallymaster.entity.CompetitionIncidentEntity sos, CompetitionResultCompetitorResponse r) {
    var e=sos.getRallyEntry(); return new LiveViewCompetitorResponse(e==null?null:e.getCarNumber(), e==null?null:e.getDriverLastName(), e==null?null:e.getNavigatorLastName(),
      sos.getOccurredAt()==null?null:sos.getOccurredAt().toInstant(ZoneOffset.UTC).toEpochMilli(), sos.getLatitude(),sos.getLongitude(),null,null,null, r == null ? 0 : r.provisionalTotalScore(), r == null ? 0 : r.officialTotalScore(), r == null || r.checkpointResults().isEmpty() ? null : r.checkpointResults().getLast().status(), r == null ? List.of() : r.checkpointResults().stream().map(x -> "CP " + x.checkpointNumber()).toList(), sos.getId(), sos.getMessage(), sos.getOccurredAt()==null?null:sos.getOccurredAt().toInstant(ZoneOffset.UTC).toEpochMilli()); }
}
