package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.CompetitorCheckpointBackupEvidenceDTO;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointBackupEvidenceEntity;
import com.rallyapp.rallymaster.service.base.BaseCompetitorCheckpointBackupEvidenceServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompetitorCheckpointBackupEvidenceServiceImpl
  extends BaseCompetitorCheckpointBackupEvidenceServiceImpl<CompetitorCheckpointBackupEvidenceDTO, CompetitorCheckpointBackupEvidenceEntity,Long>
  implements CompetitorCheckpointBackupEvidenceService
{
  
  @Autowired
  protected CompetitorCheckpointBackupEvidenceMapper competitorCheckpointBackupEvidenceMapper;

  
  protected CompetitorCheckpointBackupEvidenceEntity toEntity (CompetitorCheckpointBackupEvidenceDTO dto) {
    CompetitorCheckpointBackupEvidenceEntity entity = competitorCheckpointBackupEvidenceMapper.toEntity(dto);
    return entity;
  }
  
  protected List<CompetitorCheckpointBackupEvidenceEntity> toEntities (List<CompetitorCheckpointBackupEvidenceDTO> dtos) {
    return competitorCheckpointBackupEvidenceMapper.toEntities(dtos);
  }

  protected CompetitorCheckpointBackupEvidenceDTO toDto (CompetitorCheckpointBackupEvidenceEntity entity) {
    return competitorCheckpointBackupEvidenceMapper.toDto(entity);
  }
  
  protected List<CompetitorCheckpointBackupEvidenceDTO> toDtos (List<CompetitorCheckpointBackupEvidenceEntity> entities) {
    return competitorCheckpointBackupEvidenceMapper.toDtos(entities);
  }

}
