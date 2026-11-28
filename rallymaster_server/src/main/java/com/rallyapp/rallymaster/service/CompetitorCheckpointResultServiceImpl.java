package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.CompetitorCheckpointResultDTO;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.service.base.BaseCompetitorCheckpointResultServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompetitorCheckpointResultServiceImpl
  extends BaseCompetitorCheckpointResultServiceImpl<CompetitorCheckpointResultDTO, CompetitorCheckpointResultEntity,Long>
  implements CompetitorCheckpointResultService
{
  
  @Autowired
  protected CompetitorCheckpointResultMapper competitorCheckpointResultMapper;

  
  protected CompetitorCheckpointResultEntity toEntity (CompetitorCheckpointResultDTO dto) {
    CompetitorCheckpointResultEntity entity = competitorCheckpointResultMapper.toEntity(dto);
    return entity;
  }
  
  protected List<CompetitorCheckpointResultEntity> toEntities (List<CompetitorCheckpointResultDTO> dtos) {
    return competitorCheckpointResultMapper.toEntities(dtos);
  }

  protected CompetitorCheckpointResultDTO toDto (CompetitorCheckpointResultEntity entity) {
    return competitorCheckpointResultMapper.toDto(entity);
  }
  
  protected List<CompetitorCheckpointResultDTO> toDtos (List<CompetitorCheckpointResultEntity> entities) {
    return competitorCheckpointResultMapper.toDtos(entities);
  }

}
