package com.rallyapp.rallymaster.service.base;


import com.rallyapp.rallymaster.dto.base.BaseCompetitorLiveLocationDTO;
import com.rallyapp.rallymaster.service.ServiceException;
import java.time.LocalDateTime;
import java.util.List;

public interface BaseCompetitorLiveLocationService<D extends BaseCompetitorLiveLocationDTO, ID> extends EntityService<D, ID> {

	public D fetchByOrganizationIdAndRallyEntryIdAndRouteId (Long rallyEntryId, Long routeId);
}
