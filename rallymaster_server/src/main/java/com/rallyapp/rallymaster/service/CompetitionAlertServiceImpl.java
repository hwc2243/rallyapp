package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.CompetitionAlertDTO;
import com.rallyapp.rallymaster.dto.CompetitionAlertRecipientDTO;
import com.rallyapp.rallymaster.entity.CompetitionAlertEntity;
import com.rallyapp.rallymaster.service.base.BaseCompetitionAlertServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompetitionAlertServiceImpl
  extends BaseCompetitionAlertServiceImpl<CompetitionAlertDTO, CompetitionAlertEntity,Long>
  implements CompetitionAlertService
{
  
  @Autowired
  protected CompetitionAlertMapper competitionAlertMapper;

  
  protected CompetitionAlertEntity toEntity (CompetitionAlertDTO dto) {
    CompetitionAlertEntity entity = competitionAlertMapper.toEntity(dto);
    return entity;
  }
  
  protected List<CompetitionAlertEntity> toEntities (List<CompetitionAlertDTO> dtos) {
    return competitionAlertMapper.toEntities(dtos);
  }

  protected CompetitionAlertDTO toDto (CompetitionAlertEntity entity) {
    return competitionAlertMapper.toDto(entity);
  }
  
  protected List<CompetitionAlertDTO> toDtos (List<CompetitionAlertEntity> entities) {
    return competitionAlertMapper.toDtos(entities);
  }

  protected Collection<CompetitionAlertRecipientDTO> toRecipientsDtos (CompetitionAlertEntity entity) {
    return competitionAlertMapper.recipientsToDtos(entity.getRecipients());
  }
}
