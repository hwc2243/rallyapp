package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.CompetitorTimeAllowanceSnapshotDTO;
import com.rallyapp.rallymaster.entity.CompetitorTimeAllowanceSnapshotEntity;
import com.rallyapp.rallymaster.service.base.BaseCompetitorTimeAllowanceSnapshotServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompetitorTimeAllowanceSnapshotServiceImpl
  extends BaseCompetitorTimeAllowanceSnapshotServiceImpl<CompetitorTimeAllowanceSnapshotDTO, CompetitorTimeAllowanceSnapshotEntity,Long>
  implements CompetitorTimeAllowanceSnapshotService
{
  
  @Autowired
  protected CompetitorTimeAllowanceSnapshotMapper competitorTimeAllowanceSnapshotMapper;

  
  protected CompetitorTimeAllowanceSnapshotEntity toEntity (CompetitorTimeAllowanceSnapshotDTO dto) {
    CompetitorTimeAllowanceSnapshotEntity entity = competitorTimeAllowanceSnapshotMapper.toEntity(dto);
    return entity;
  }
  
  protected List<CompetitorTimeAllowanceSnapshotEntity> toEntities (List<CompetitorTimeAllowanceSnapshotDTO> dtos) {
    return competitorTimeAllowanceSnapshotMapper.toEntities(dtos);
  }

  protected CompetitorTimeAllowanceSnapshotDTO toDto (CompetitorTimeAllowanceSnapshotEntity entity) {
    return competitorTimeAllowanceSnapshotMapper.toDto(entity);
  }
  
  protected List<CompetitorTimeAllowanceSnapshotDTO> toDtos (List<CompetitorTimeAllowanceSnapshotEntity> entities) {
    return competitorTimeAllowanceSnapshotMapper.toDtos(entities);
  }

}
