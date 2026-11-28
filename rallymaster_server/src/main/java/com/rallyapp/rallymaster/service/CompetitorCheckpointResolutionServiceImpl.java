package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.CompetitorCheckpointResolutionDTO;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResolutionEntity;
import com.rallyapp.rallymaster.service.base.BaseCompetitorCheckpointResolutionServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompetitorCheckpointResolutionServiceImpl
  extends BaseCompetitorCheckpointResolutionServiceImpl<CompetitorCheckpointResolutionDTO, CompetitorCheckpointResolutionEntity,Long>
  implements CompetitorCheckpointResolutionService
{
  
  @Autowired
  protected CompetitorCheckpointResolutionMapper competitorCheckpointResolutionMapper;

  
  protected CompetitorCheckpointResolutionEntity toEntity (CompetitorCheckpointResolutionDTO dto) {
    CompetitorCheckpointResolutionEntity entity = competitorCheckpointResolutionMapper.toEntity(dto);
    return entity;
  }
  
  protected List<CompetitorCheckpointResolutionEntity> toEntities (List<CompetitorCheckpointResolutionDTO> dtos) {
    return competitorCheckpointResolutionMapper.toEntities(dtos);
  }

  protected CompetitorCheckpointResolutionDTO toDto (CompetitorCheckpointResolutionEntity entity) {
    return competitorCheckpointResolutionMapper.toDto(entity);
  }
  
  protected List<CompetitorCheckpointResolutionDTO> toDtos (List<CompetitorCheckpointResolutionEntity> entities) {
    return competitorCheckpointResolutionMapper.toDtos(entities);
  }

}
