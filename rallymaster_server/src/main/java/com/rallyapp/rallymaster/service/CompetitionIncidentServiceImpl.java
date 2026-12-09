package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.CompetitionIncidentDTO;
import com.rallyapp.rallymaster.entity.CompetitionIncidentEntity;
import com.rallyapp.rallymaster.service.base.BaseCompetitionIncidentServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompetitionIncidentServiceImpl
  extends BaseCompetitionIncidentServiceImpl<CompetitionIncidentDTO, CompetitionIncidentEntity,Long>
  implements CompetitionIncidentService
{
  
  @Autowired
  protected CompetitionIncidentMapper competitionIncidentMapper;

  
  protected CompetitionIncidentEntity toEntity (CompetitionIncidentDTO dto) {
    CompetitionIncidentEntity entity = competitionIncidentMapper.toEntity(dto);
    return entity;
  }
  
  protected List<CompetitionIncidentEntity> toEntities (List<CompetitionIncidentDTO> dtos) {
    return competitionIncidentMapper.toEntities(dtos);
  }

  protected CompetitionIncidentDTO toDto (CompetitionIncidentEntity entity) {
    return competitionIncidentMapper.toDto(entity);
  }
  
  protected List<CompetitionIncidentDTO> toDtos (List<CompetitionIncidentEntity> entities) {
    return competitionIncidentMapper.toDtos(entities);
  }

}
