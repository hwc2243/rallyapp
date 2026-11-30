package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.CompetitionDeviceCredentialDTO;
import com.rallyapp.rallymaster.entity.CompetitionDeviceCredentialEntity;
import com.rallyapp.rallymaster.service.base.BaseCompetitionDeviceCredentialServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompetitionDeviceCredentialServiceImpl
  extends BaseCompetitionDeviceCredentialServiceImpl<CompetitionDeviceCredentialDTO, CompetitionDeviceCredentialEntity,Long>
  implements CompetitionDeviceCredentialService
{
  
  @Autowired
  protected CompetitionDeviceCredentialMapper competitionDeviceCredentialMapper;

  
  protected CompetitionDeviceCredentialEntity toEntity (CompetitionDeviceCredentialDTO dto) {
    CompetitionDeviceCredentialEntity entity = competitionDeviceCredentialMapper.toEntity(dto);
    return entity;
  }
  
  protected List<CompetitionDeviceCredentialEntity> toEntities (List<CompetitionDeviceCredentialDTO> dtos) {
    return competitionDeviceCredentialMapper.toEntities(dtos);
  }

  protected CompetitionDeviceCredentialDTO toDto (CompetitionDeviceCredentialEntity entity) {
    return competitionDeviceCredentialMapper.toDto(entity);
  }
  
  protected List<CompetitionDeviceCredentialDTO> toDtos (List<CompetitionDeviceCredentialEntity> entities) {
    return competitionDeviceCredentialMapper.toDtos(entities);
  }

}
