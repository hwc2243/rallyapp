package com.rallyapp.rallymaster.service.base;


import com.rallyapp.rallymaster.dto.base.BaseCompetitorCheckpointResolutionDTO;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionDecision;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionFinalResult;
import com.rallyapp.rallymaster.service.ServiceException;
import java.time.LocalDateTime;
import java.util.List;

public interface BaseCompetitorCheckpointResolutionService<D extends BaseCompetitorCheckpointResolutionDTO, ID> extends EntityService<D, ID> {

	public D fetchByOrganizationIdAndCheckpointResultId (Long checkpointResultId);
}
