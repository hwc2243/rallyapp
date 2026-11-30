package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.compete.CompetitionBackupEvidenceRequest;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointBackupEvidenceEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CheckpointCheckpointType;
import com.rallyapp.rallymaster.model.RouteStatus;
import com.rallyapp.rallymaster.persistence.CheckpointPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorCheckpointBackupEvidencePersistence;
import com.rallyapp.rallymaster.persistence.RoutePersistence;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Stores paired-device evidence without allowing it to become official automatically. */
@Service
public class CompetitionBackupEvidenceService {
  private final CompetitionDeviceCredentialAuthority credentials;
  private final RoutePersistence routes;
  private final CheckpointPersistence checkpoints;
  private final CompetitorCheckpointBackupEvidencePersistence evidence;

  public CompetitionBackupEvidenceService(CompetitionDeviceCredentialAuthority credentials,
      RoutePersistence routes, CheckpointPersistence checkpoints,
      CompetitorCheckpointBackupEvidencePersistence evidence) {
    this.credentials = credentials; this.routes = routes; this.checkpoints = checkpoints; this.evidence = evidence;
  }

  @Transactional
  public void submit(Long routeId, String authorization, CompetitionBackupEvidenceRequest request) {
    if (request == null || request.submissionId() == null || request.submissionId().isBlank()
        || request.checkpointId() == null || request.actualArrivalEpochMillis() == null) {
      throw new CompetitionResultSubmissionException("Complete backup evidence is required.");
    }
    var entry = credentials.authorize(authorization, routeId, false);
    if (credentials.authorize(authorization, routeId, false).getId() == null) throw new CompetitionAuthenticationException();
    RouteEntity route = routes.findById(routeId).orElseThrow(CompetitionAuthenticationException::new);
    if (route.getStatus() != RouteStatus.ACTIVE) throw new CompetitionAuthenticationException();
    var checkpoint = checkpoints.findById(request.checkpointId())
        .orElseThrow(() -> new CompetitionResultSubmissionException("Checkpoint was not found."));
    if (checkpoint.getRoute() == null || !routeId.equals(checkpoint.getRoute().getId())
        || checkpoint.getCheckpointType() != CheckpointCheckpointType.TIMED_CONTROL) {
      throw new CompetitionResultSubmissionException("Backup evidence must be for a timed control.");
    }
    var value = evidence.findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(
        entry.getOrganizationId(), entry.getId(), checkpoint.getId());
    if (value == null) value = new CompetitorCheckpointBackupEvidenceEntity();
    value.setOrganizationId(entry.getOrganizationId()); value.setRallyEntry(entry); value.setRoute(route);
    value.setCheckpoint(checkpoint); value.setSubmissionId(request.submissionId());
    value.setActualArrivalEpochMillis(request.actualArrivalEpochMillis());
    value.setPrimaryAppliedTaMillis(request.primaryAppliedTaMillis()); value.setClientPoints(request.clientPoints());
    value.setUploadedAt(LocalDateTime.now(ZoneOffset.UTC)); evidence.save(value);
  }
}
