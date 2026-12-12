package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.CompetitionAlertRecipientDTO;
import com.rallyapp.rallymaster.entity.CompetitionAlertRecipientEntity;
import com.rallyapp.rallymaster.service.base.BaseCompetitionAlertRecipientServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompetitionAlertRecipientServiceImpl
  extends BaseCompetitionAlertRecipientServiceImpl<CompetitionAlertRecipientDTO, CompetitionAlertRecipientEntity,Long>
  implements CompetitionAlertRecipientService
{
  
  @Autowired
  protected CompetitionAlertRecipientMapper competitionAlertRecipientMapper;

  
  protected CompetitionAlertRecipientEntity toEntity (CompetitionAlertRecipientDTO dto) {
    CompetitionAlertRecipientEntity entity = competitionAlertRecipientMapper.toEntity(dto);
    return entity;
  }
  
  protected List<CompetitionAlertRecipientEntity> toEntities (List<CompetitionAlertRecipientDTO> dtos) {
    return competitionAlertRecipientMapper.toEntities(dtos);
  }

  protected CompetitionAlertRecipientDTO toDto (CompetitionAlertRecipientEntity entity) {
    return competitionAlertRecipientMapper.toDto(entity);
  }
  
  protected List<CompetitionAlertRecipientDTO> toDtos (List<CompetitionAlertRecipientEntity> entities) {
    return competitionAlertRecipientMapper.toDtos(entities);
  }

}
