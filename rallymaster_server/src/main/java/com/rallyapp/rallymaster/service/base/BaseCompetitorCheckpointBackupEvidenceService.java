package com.rallyapp.rallymaster.service.base;


import com.rallyapp.rallymaster.dto.base.BaseCompetitorCheckpointBackupEvidenceDTO;
import com.rallyapp.rallymaster.service.ServiceException;
import java.time.LocalDateTime;
import java.util.List;

public interface BaseCompetitorCheckpointBackupEvidenceService<D extends BaseCompetitorCheckpointBackupEvidenceDTO, ID> extends EntityService<D, ID> {

	public D fetchByOrganizationIdAndRallyEntryIdAndCheckpointId (Long rallyEntryId, Long checkpointId);

	public D fetchByOrganizationIdAndRallyEntryIdAndSubmissionId (Long rallyEntryId, String submissionId);
	public List<D> findByRouteId (Long routeId);
}
