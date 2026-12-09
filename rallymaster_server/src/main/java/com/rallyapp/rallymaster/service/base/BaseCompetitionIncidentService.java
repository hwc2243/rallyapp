package com.rallyapp.rallymaster.service.base;


import com.rallyapp.rallymaster.dto.base.BaseCompetitionIncidentDTO;
import com.rallyapp.rallymaster.model.CompetitionIncidentIncidentType;
import com.rallyapp.rallymaster.model.CompetitionIncidentStatus;
import com.rallyapp.rallymaster.service.ServiceException;
import java.time.LocalDateTime;
import java.util.List;

public interface BaseCompetitionIncidentService<D extends BaseCompetitionIncidentDTO, ID> extends EntityService<D, ID> {

	public D fetchByOrganizationIdAndRallyEntryIdAndIncidentId (Long rallyEntryId, String incidentId);
	public List<D> findByRouteId (Long routeId);
}
