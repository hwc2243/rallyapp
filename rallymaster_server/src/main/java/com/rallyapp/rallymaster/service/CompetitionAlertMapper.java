package com.rallyapp.rallymaster.service;



import com.rallyapp.rallymaster.dto.CompetitionAlertDTO;
import com.rallyapp.rallymaster.dto.CompetitionAlertRecipientDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.entity.CompetitionAlertEntity;
import com.rallyapp.rallymaster.entity.CompetitionAlertRecipientEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import java.util.List;
import java.util.Set;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.SubclassMapping;

@Mapper(componentModel = "spring")
public interface CompetitionAlertMapper {

  @Named("competitionAlertDefault")
  CompetitionAlertDTO toDto(CompetitionAlertEntity entity);

  @Named("competitionAlertShallow")
  CompetitionAlertDTO toDtoShallow(CompetitionAlertEntity entity);


  @Named("competitionAlertRecipientDefault")
  CompetitionAlertRecipientDTO competitionAlertRecipientToDto(
      CompetitionAlertRecipientEntity entity
  );



  @IterableMapping(qualifiedByName = "competitionAlertRecipientDefault")
  List<CompetitionAlertRecipientDTO> recipientsToDtos(
      List<CompetitionAlertRecipientEntity> entities
  );


  @Mapping(target = "route", ignore = true)
  @Mapping(target = "recipients", ignore = true)
  CompetitionAlertEntity toEntity(CompetitionAlertDTO dto);

  @IterableMapping(qualifiedByName = "competitionAlertDefault")
  List<CompetitionAlertDTO> toDtos(List<CompetitionAlertEntity> entities);

  @IterableMapping(qualifiedByName = "competitionAlertShallow")
  List<CompetitionAlertDTO> toDtosShallow(List<CompetitionAlertEntity> entities);

  List<CompetitionAlertEntity> toEntities(List<CompetitionAlertDTO> dtos);
}
