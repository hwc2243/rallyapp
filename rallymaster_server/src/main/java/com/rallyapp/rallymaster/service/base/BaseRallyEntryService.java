package com.rallyapp.rallymaster.service.base;


import com.rallyapp.rallymaster.dto.base.BaseRallyEntryDTO;
import com.rallyapp.rallymaster.dto.CompetitorCheckpointResultDTO;
import com.rallyapp.rallymaster.dto.CompetitorTimeAllowanceDTO;
import com.rallyapp.rallymaster.service.ServiceException;
import java.util.Collection;
import java.util.List;

public interface BaseRallyEntryService<D extends BaseRallyEntryDTO, ID> extends EntityService<D, ID> {

	public D fetchByOrganizationIdAndRouteIdAndCarNumber (Long routeId, Long carNumber);

	public D fetchByOrganizationIdAndRouteIdAndPrimaryDeviceId (Long routeId, String primaryDeviceId);
	public List<D> findByRallyId (Long rallyId);
	public Collection<CompetitorCheckpointResultDTO> getCheckpointResults (ID id) throws ServiceException;
	public Collection<CompetitorTimeAllowanceDTO> getTimeAllowances (ID id) throws ServiceException;
}
