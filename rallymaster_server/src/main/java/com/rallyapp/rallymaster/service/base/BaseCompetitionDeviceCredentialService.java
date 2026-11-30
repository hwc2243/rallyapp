package com.rallyapp.rallymaster.service.base;


import com.rallyapp.rallymaster.dto.base.BaseCompetitionDeviceCredentialDTO;
import com.rallyapp.rallymaster.model.CompetitionDeviceCredentialDeviceRole;
import com.rallyapp.rallymaster.service.ServiceException;
import java.time.LocalDateTime;
import java.util.List;

public interface BaseCompetitionDeviceCredentialService<D extends BaseCompetitionDeviceCredentialDTO, ID> extends EntityService<D, ID> {

	public D fetchByOrganizationIdAndCredentialId (String credentialId);
	public List<D> findByRallyEntryId (Long rallyEntryId);
	public List<D> findByRouteId (Long routeId);
}
