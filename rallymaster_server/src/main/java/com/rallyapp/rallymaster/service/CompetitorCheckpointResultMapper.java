package com.rallyapp.rallymaster.service;



import com.rallyapp.rallymaster.dto.CheckpointDTO;
import com.rallyapp.rallymaster.dto.CompetitorCheckpointResultDTO;
import com.rallyapp.rallymaster.dto.CompetitorTelemetryDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.entity.CompetitorTelemetryEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import java.util.List;
import java.util.Set;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.SubclassMapping;

@Mapper(componentModel = "spring")
public interface CompetitorCheckpointResultMapper {

  @Named("competitorCheckpointResultDefault")
  CompetitorCheckpointResultDTO toDto(CompetitorCheckpointResultEntity entity);

  @Named("competitorCheckpointResultShallow")
  CompetitorCheckpointResultDTO toDtoShallow(CompetitorCheckpointResultEntity entity);



  @Mapping(target = "rallyEntry", ignore = true)
  @Mapping(target = "route", ignore = true)
  @Mapping(target = "checkpoint", ignore = true)
  @Mapping(target = "telemetry", ignore = true)
  CompetitorCheckpointResultEntity toEntity(CompetitorCheckpointResultDTO dto);

  @IterableMapping(qualifiedByName = "competitorCheckpointResultDefault")
  List<CompetitorCheckpointResultDTO> toDtos(List<CompetitorCheckpointResultEntity> entities);

  @IterableMapping(qualifiedByName = "competitorCheckpointResultShallow")
  List<CompetitorCheckpointResultDTO> toDtosShallow(List<CompetitorCheckpointResultEntity> entities);

  List<CompetitorCheckpointResultEntity> toEntities(List<CompetitorCheckpointResultDTO> dtos);
}
