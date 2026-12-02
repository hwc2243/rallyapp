package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.CompetitorLiveLocationDTO;
import com.rallyapp.rallymaster.entity.CompetitorLiveLocationEntity;
import com.rallyapp.rallymaster.service.base.BaseCompetitorLiveLocationServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompetitorLiveLocationServiceImpl
  extends BaseCompetitorLiveLocationServiceImpl<CompetitorLiveLocationDTO, CompetitorLiveLocationEntity,Long>
  implements CompetitorLiveLocationService
{
  
  @Autowired
  protected CompetitorLiveLocationMapper competitorLiveLocationMapper;

  
  protected CompetitorLiveLocationEntity toEntity (CompetitorLiveLocationDTO dto) {
    CompetitorLiveLocationEntity entity = competitorLiveLocationMapper.toEntity(dto);
    return entity;
  }
  
  protected List<CompetitorLiveLocationEntity> toEntities (List<CompetitorLiveLocationDTO> dtos) {
    return competitorLiveLocationMapper.toEntities(dtos);
  }

  protected CompetitorLiveLocationDTO toDto (CompetitorLiveLocationEntity entity) {
    return competitorLiveLocationMapper.toDto(entity);
  }
  
  protected List<CompetitorLiveLocationDTO> toDtos (List<CompetitorLiveLocationEntity> entities) {
    return competitorLiveLocationMapper.toDtos(entities);
  }

}
