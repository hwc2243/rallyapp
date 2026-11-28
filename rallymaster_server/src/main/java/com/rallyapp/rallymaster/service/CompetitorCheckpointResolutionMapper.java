package com.rallyapp.rallymaster.service;



import com.rallyapp.rallymaster.dto.CompetitorCheckpointResolutionDTO;
import com.rallyapp.rallymaster.dto.CompetitorCheckpointResultDTO;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResolutionEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import java.util.List;
import java.util.Set;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.SubclassMapping;

@Mapper(componentModel = "spring")
public interface CompetitorCheckpointResolutionMapper {

  @Named("competitorCheckpointResolutionDefault")
  CompetitorCheckpointResolutionDTO toDto(CompetitorCheckpointResolutionEntity entity);

  @Named("competitorCheckpointResolutionShallow")
  CompetitorCheckpointResolutionDTO toDtoShallow(CompetitorCheckpointResolutionEntity entity);



  @Mapping(target = "checkpointResult", ignore = true)
  CompetitorCheckpointResolutionEntity toEntity(CompetitorCheckpointResolutionDTO dto);

  @IterableMapping(qualifiedByName = "competitorCheckpointResolutionDefault")
  List<CompetitorCheckpointResolutionDTO> toDtos(List<CompetitorCheckpointResolutionEntity> entities);

  @IterableMapping(qualifiedByName = "competitorCheckpointResolutionShallow")
  List<CompetitorCheckpointResolutionDTO> toDtosShallow(List<CompetitorCheckpointResolutionEntity> entities);

  List<CompetitorCheckpointResolutionEntity> toEntities(List<CompetitorCheckpointResolutionDTO> dtos);
}
