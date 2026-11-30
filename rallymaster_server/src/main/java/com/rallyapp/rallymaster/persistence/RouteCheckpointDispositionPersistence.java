package com.rallyapp.rallymaster.persistence;

import com.rallyapp.rallymaster.entity.RouteCheckpointDispositionEntity;
import com.rallyapp.rallymaster.persistence.base.BaseRouteCheckpointDispositionPersistence;

public interface RouteCheckpointDispositionPersistence extends BaseRouteCheckpointDispositionPersistence<RouteCheckpointDispositionEntity,Long>
{
  RouteCheckpointDispositionEntity findFirstByOrganizationIdAndRouteIdAndCheckpointId(
      Long organizationId, Long routeId, Long checkpointId);
} 
