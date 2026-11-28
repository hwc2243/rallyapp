package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.CompetitorTimeAllowanceDTO;
import com.rallyapp.rallymaster.entity.CompetitorTimeAllowanceEntity;
import com.rallyapp.rallymaster.service.base.BaseCompetitorTimeAllowanceServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompetitorTimeAllowanceServiceImpl
  extends BaseCompetitorTimeAllowanceServiceImpl<CompetitorTimeAllowanceDTO, CompetitorTimeAllowanceEntity,Long>
  implements CompetitorTimeAllowanceService
{
  
  @Autowired
  protected CompetitorTimeAllowanceMapper competitorTimeAllowanceMapper;

  
  protected CompetitorTimeAllowanceEntity toEntity (CompetitorTimeAllowanceDTO dto) {
    CompetitorTimeAllowanceEntity entity = competitorTimeAllowanceMapper.toEntity(dto);
    return entity;
  }
  
  protected List<CompetitorTimeAllowanceEntity> toEntities (List<CompetitorTimeAllowanceDTO> dtos) {
    return competitorTimeAllowanceMapper.toEntities(dtos);
  }

  protected CompetitorTimeAllowanceDTO toDto (CompetitorTimeAllowanceEntity entity) {
    return competitorTimeAllowanceMapper.toDto(entity);
  }
  
  protected List<CompetitorTimeAllowanceDTO> toDtos (List<CompetitorTimeAllowanceEntity> entities) {
    return competitorTimeAllowanceMapper.toDtos(entities);
  }

}
