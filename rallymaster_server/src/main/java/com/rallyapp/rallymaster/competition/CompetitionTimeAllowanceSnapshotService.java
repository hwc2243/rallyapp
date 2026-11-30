package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.compete.CompetitionTimeAllowanceSnapshotRequest;
import com.rallyapp.rallymaster.entity.CompetitorTimeAllowanceSnapshotEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CheckpointCheckpointType;
import com.rallyapp.rallymaster.persistence.CheckpointPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorTimeAllowanceSnapshotPersistence;
import com.rallyapp.rallymaster.persistence.RoutePersistence;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompetitionTimeAllowanceSnapshotService {
  private final CompetitionDeviceCredentialAuthority credentials; private final RoutePersistence routes;
  private final CheckpointPersistence checkpoints; private final CompetitorTimeAllowanceSnapshotPersistence snapshots;
  public CompetitionTimeAllowanceSnapshotService(CompetitionDeviceCredentialAuthority credentials, RoutePersistence routes,
      CheckpointPersistence checkpoints, CompetitorTimeAllowanceSnapshotPersistence snapshots) {
    this.credentials = credentials; this.routes = routes; this.checkpoints = checkpoints; this.snapshots = snapshots;
  }
  @Transactional public void save(Long routeId, String authorization, CompetitionTimeAllowanceSnapshotRequest request) {
    if (request == null || request.checkpointId() == null || request.amountMillis() == null || request.amountMillis() < 0) throw new CompetitionResultSubmissionException("A non-negative TA snapshot is required.");
    var entry = credentials.authorize(authorization, routeId, true);
    RouteEntity route = routes.findById(routeId).orElseThrow(CompetitionAuthenticationException::new);
    var checkpoint = checkpoints.findById(request.checkpointId()).orElseThrow(() -> new CompetitionResultSubmissionException("Checkpoint was not found."));
    if (checkpoint.getRoute() == null || !routeId.equals(checkpoint.getRoute().getId()) || checkpoint.getCheckpointType() != CheckpointCheckpointType.TIMED_CONTROL) throw new CompetitionResultSubmissionException("TA must target a timed control.");
    var value = snapshots.findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(entry.getOrganizationId(), entry.getId(), checkpoint.getId());
    if (value == null) value = new CompetitorTimeAllowanceSnapshotEntity();
    value.setOrganizationId(entry.getOrganizationId()); value.setRallyEntry(entry); value.setRoute(route); value.setCheckpoint(checkpoint); value.setAmountMillis(request.amountMillis()); value.setRecordedAt(LocalDateTime.now(ZoneOffset.UTC)); snapshots.save(value);
  }
}
