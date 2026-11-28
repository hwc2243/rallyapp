package com.rallyapp.rallymaster.service.base;


import com.rallyapp.rallymaster.dto.base.BaseCompetitorCheckpointResultDTO;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultClientResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultServerResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultStatus;
import com.rallyapp.rallymaster.service.ServiceException;
import java.time.LocalDateTime;
import java.util.List;

public interface BaseCompetitorCheckpointResultService<D extends BaseCompetitorCheckpointResultDTO, ID> extends EntityService<D, ID> {

	public D fetchByOrganizationIdAndRallyEntryIdAndSubmissionId (Long rallyEntryId, String submissionId);

	public D fetchByOrganizationIdAndRallyEntryIdAndCheckpointId (Long rallyEntryId, Long checkpointId);
	public List<D> findByRouteId (Long routeId);
	public List<D> findByTelemetryId (Long telemetryId);
}
