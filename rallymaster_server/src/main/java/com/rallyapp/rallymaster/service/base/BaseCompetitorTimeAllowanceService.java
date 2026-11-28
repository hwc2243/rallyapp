package com.rallyapp.rallymaster.service.base;


import com.rallyapp.rallymaster.dto.base.BaseCompetitorTimeAllowanceDTO;
import com.rallyapp.rallymaster.service.ServiceException;
import java.time.LocalDateTime;
import java.util.List;

public interface BaseCompetitorTimeAllowanceService<D extends BaseCompetitorTimeAllowanceDTO, ID> extends EntityService<D, ID> {

	public D fetchByOrganizationIdAndRallyEntryIdAndSubmissionId (Long rallyEntryId, String submissionId);

	public D fetchByOrganizationIdAndRallyEntryIdAndCheckpointId (Long rallyEntryId, Long checkpointId);
	public List<D> findByRouteId (Long routeId);
}
