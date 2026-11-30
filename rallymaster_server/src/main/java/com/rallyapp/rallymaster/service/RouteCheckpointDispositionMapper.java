package com.rallyapp.rallymaster.service;



import com.rallyapp.rallymaster.dto.CheckpointDTO;
import com.rallyapp.rallymaster.dto.RouteCheckpointDispositionDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.RouteCheckpointDispositionEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import java.util.List;
import java.util.Set;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.SubclassMapping;

@Mapper(componentModel = "spring")
public interface RouteCheckpointDispositionMapper {

  @Named("routeCheckpointDispositionDefault")
  RouteCheckpointDispositionDTO toDto(RouteCheckpointDispositionEntity entity);

  @Named("routeCheckpointDispositionShallow")
  RouteCheckpointDispositionDTO toDtoShallow(RouteCheckpointDispositionEntity entity);



  @Mapping(target = "route", ignore = true)
  @Mapping(target = "checkpoint", ignore = true)
  RouteCheckpointDispositionEntity toEntity(RouteCheckpointDispositionDTO dto);

  @IterableMapping(qualifiedByName = "routeCheckpointDispositionDefault")
  List<RouteCheckpointDispositionDTO> toDtos(List<RouteCheckpointDispositionEntity> entities);

  @IterableMapping(qualifiedByName = "routeCheckpointDispositionShallow")
  List<RouteCheckpointDispositionDTO> toDtosShallow(List<RouteCheckpointDispositionEntity> entities);

  List<RouteCheckpointDispositionEntity> toEntities(List<RouteCheckpointDispositionDTO> dtos);
}
