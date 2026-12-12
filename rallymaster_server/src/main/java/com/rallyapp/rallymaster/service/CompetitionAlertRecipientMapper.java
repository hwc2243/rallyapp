package com.rallyapp.rallymaster.service;



import com.rallyapp.rallymaster.dto.CompetitionAlertDTO;
import com.rallyapp.rallymaster.dto.CompetitionAlertRecipientDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.entity.CompetitionAlertEntity;
import com.rallyapp.rallymaster.entity.CompetitionAlertRecipientEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import java.util.List;
import java.util.Set;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.SubclassMapping;

@Mapper(componentModel = "spring")
public interface CompetitionAlertRecipientMapper {

  @Named("competitionAlertRecipientDefault")
  CompetitionAlertRecipientDTO toDto(CompetitionAlertRecipientEntity entity);

  @Named("competitionAlertRecipientShallow")
  CompetitionAlertRecipientDTO toDtoShallow(CompetitionAlertRecipientEntity entity);



  @Mapping(target = "alert", ignore = true)
  @Mapping(target = "rallyEntry", ignore = true)
  CompetitionAlertRecipientEntity toEntity(CompetitionAlertRecipientDTO dto);

  @IterableMapping(qualifiedByName = "competitionAlertRecipientDefault")
  List<CompetitionAlertRecipientDTO> toDtos(List<CompetitionAlertRecipientEntity> entities);

  @IterableMapping(qualifiedByName = "competitionAlertRecipientShallow")
  List<CompetitionAlertRecipientDTO> toDtosShallow(List<CompetitionAlertRecipientEntity> entities);

  List<CompetitionAlertRecipientEntity> toEntities(List<CompetitionAlertRecipientDTO> dtos);
}
