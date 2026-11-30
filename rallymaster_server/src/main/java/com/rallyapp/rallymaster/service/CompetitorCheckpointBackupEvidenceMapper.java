package com.rallyapp.rallymaster.service;



import com.rallyapp.rallymaster.dto.CheckpointDTO;
import com.rallyapp.rallymaster.dto.CompetitorCheckpointBackupEvidenceDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointBackupEvidenceEntity;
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
public interface CompetitorCheckpointBackupEvidenceMapper {

  @Named("competitorCheckpointBackupEvidenceDefault")
  CompetitorCheckpointBackupEvidenceDTO toDto(CompetitorCheckpointBackupEvidenceEntity entity);

  @Named("competitorCheckpointBackupEvidenceShallow")
  CompetitorCheckpointBackupEvidenceDTO toDtoShallow(CompetitorCheckpointBackupEvidenceEntity entity);



  @Mapping(target = "rallyEntry", ignore = true)
  @Mapping(target = "route", ignore = true)
  @Mapping(target = "checkpoint", ignore = true)
  CompetitorCheckpointBackupEvidenceEntity toEntity(CompetitorCheckpointBackupEvidenceDTO dto);

  @IterableMapping(qualifiedByName = "competitorCheckpointBackupEvidenceDefault")
  List<CompetitorCheckpointBackupEvidenceDTO> toDtos(List<CompetitorCheckpointBackupEvidenceEntity> entities);

  @IterableMapping(qualifiedByName = "competitorCheckpointBackupEvidenceShallow")
  List<CompetitorCheckpointBackupEvidenceDTO> toDtosShallow(List<CompetitorCheckpointBackupEvidenceEntity> entities);

  List<CompetitorCheckpointBackupEvidenceEntity> toEntities(List<CompetitorCheckpointBackupEvidenceDTO> dtos);
}
