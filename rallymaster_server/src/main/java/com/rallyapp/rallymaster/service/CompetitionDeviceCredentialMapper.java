package com.rallyapp.rallymaster.service;



import com.rallyapp.rallymaster.dto.CompetitionDeviceCredentialDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.entity.CompetitionDeviceCredentialEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import java.util.List;
import java.util.Set;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.SubclassMapping;

@Mapper(componentModel = "spring")
public interface CompetitionDeviceCredentialMapper {

  @Named("competitionDeviceCredentialDefault")
  CompetitionDeviceCredentialDTO toDto(CompetitionDeviceCredentialEntity entity);

  @Named("competitionDeviceCredentialShallow")
  CompetitionDeviceCredentialDTO toDtoShallow(CompetitionDeviceCredentialEntity entity);



  @Mapping(target = "rallyEntry", ignore = true)
  @Mapping(target = "route", ignore = true)
  CompetitionDeviceCredentialEntity toEntity(CompetitionDeviceCredentialDTO dto);

  @IterableMapping(qualifiedByName = "competitionDeviceCredentialDefault")
  List<CompetitionDeviceCredentialDTO> toDtos(List<CompetitionDeviceCredentialEntity> entities);

  @IterableMapping(qualifiedByName = "competitionDeviceCredentialShallow")
  List<CompetitionDeviceCredentialDTO> toDtosShallow(List<CompetitionDeviceCredentialEntity> entities);

  List<CompetitionDeviceCredentialEntity> toEntities(List<CompetitionDeviceCredentialDTO> dtos);
}
