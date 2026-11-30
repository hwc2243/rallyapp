package com.rallyapp.rallymaster.service.base;


import com.rallyapp.rallymaster.dto.base.BaseRouteCheckpointDispositionDTO;
import com.rallyapp.rallymaster.model.RouteCheckpointDispositionDisposition;
import com.rallyapp.rallymaster.service.ServiceException;
import java.time.LocalDateTime;
import java.util.List;

public interface BaseRouteCheckpointDispositionService<D extends BaseRouteCheckpointDispositionDTO, ID> extends EntityService<D, ID> {

	public D fetchByOrganizationIdAndRouteIdAndCheckpointId (Long routeId, Long checkpointId);
}
