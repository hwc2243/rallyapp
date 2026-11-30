package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.RouteCheckpointDispositionDTO;
import com.rallyapp.rallymaster.entity.RouteCheckpointDispositionEntity;
import com.rallyapp.rallymaster.service.base.BaseRouteCheckpointDispositionServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RouteCheckpointDispositionServiceImpl
  extends BaseRouteCheckpointDispositionServiceImpl<RouteCheckpointDispositionDTO, RouteCheckpointDispositionEntity,Long>
  implements RouteCheckpointDispositionService
{
  
  @Autowired
  protected RouteCheckpointDispositionMapper routeCheckpointDispositionMapper;

  
  protected RouteCheckpointDispositionEntity toEntity (RouteCheckpointDispositionDTO dto) {
    RouteCheckpointDispositionEntity entity = routeCheckpointDispositionMapper.toEntity(dto);
    return entity;
  }
  
  protected List<RouteCheckpointDispositionEntity> toEntities (List<RouteCheckpointDispositionDTO> dtos) {
    return routeCheckpointDispositionMapper.toEntities(dtos);
  }

  protected RouteCheckpointDispositionDTO toDto (RouteCheckpointDispositionEntity entity) {
    return routeCheckpointDispositionMapper.toDto(entity);
  }
  
  protected List<RouteCheckpointDispositionDTO> toDtos (List<RouteCheckpointDispositionEntity> entities) {
    return routeCheckpointDispositionMapper.toDtos(entities);
  }

}
