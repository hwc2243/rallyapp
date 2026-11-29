package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.dto.RoutePlanDTO;
import com.rallyapp.rallymaster.service.base.BaseRouteService;
import java.util.List;

public interface RouteService extends BaseRouteService<RouteDTO,Long>
{
	List<RouteDTO> findByRallyId(Long rallyId);

	RoutePlanDTO savePlan(Long routeId, RoutePlanDTO plan) throws ServiceException;

	/** Removes a derived timing plan before route instructions or controls change. */
	void invalidateTimingPlan(Long routeId) throws ServiceException;

	/** Creates a planning route with a cloned editable item graph. */
	RouteDTO copyRoute(Long routeId, String name, Double defaultSpeed) throws ServiceException;
}
