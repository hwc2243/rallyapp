package com.rallyapp.rallymaster.service;



import com.rallyapp.rallymaster.dto.CheckpointDTO;
import com.rallyapp.rallymaster.dto.CompetitorTimeAllowanceSnapshotDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.CompetitorTimeAllowanceSnapshotEntity;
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
public interface CompetitorTimeAllowanceSnapshotMapper {

  @Named("competitorTimeAllowanceSnapshotDefault")
  CompetitorTimeAllowanceSnapshotDTO toDto(CompetitorTimeAllowanceSnapshotEntity entity);

  @Named("competitorTimeAllowanceSnapshotShallow")
  CompetitorTimeAllowanceSnapshotDTO toDtoShallow(CompetitorTimeAllowanceSnapshotEntity entity);



  @Mapping(target = "rallyEntry", ignore = true)
  @Mapping(target = "route", ignore = true)
  @Mapping(target = "checkpoint", ignore = true)
  CompetitorTimeAllowanceSnapshotEntity toEntity(CompetitorTimeAllowanceSnapshotDTO dto);

  @IterableMapping(qualifiedByName = "competitorTimeAllowanceSnapshotDefault")
  List<CompetitorTimeAllowanceSnapshotDTO> toDtos(List<CompetitorTimeAllowanceSnapshotEntity> entities);

  @IterableMapping(qualifiedByName = "competitorTimeAllowanceSnapshotShallow")
  List<CompetitorTimeAllowanceSnapshotDTO> toDtosShallow(List<CompetitorTimeAllowanceSnapshotEntity> entities);

  List<CompetitorTimeAllowanceSnapshotEntity> toEntities(List<CompetitorTimeAllowanceSnapshotDTO> dtos);
}
