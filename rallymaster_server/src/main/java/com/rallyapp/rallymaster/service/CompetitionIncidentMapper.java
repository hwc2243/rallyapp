package com.rallyapp.rallymaster.service;



import com.rallyapp.rallymaster.dto.CompetitionIncidentDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.entity.CompetitionIncidentEntity;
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
public interface CompetitionIncidentMapper {

  @Named("competitionIncidentDefault")
  CompetitionIncidentDTO toDto(CompetitionIncidentEntity entity);

  @Named("competitionIncidentShallow")
  CompetitionIncidentDTO toDtoShallow(CompetitionIncidentEntity entity);



  @Mapping(target = "rallyEntry", ignore = true)
  @Mapping(target = "route", ignore = true)
  CompetitionIncidentEntity toEntity(CompetitionIncidentDTO dto);

  @IterableMapping(qualifiedByName = "competitionIncidentDefault")
  List<CompetitionIncidentDTO> toDtos(List<CompetitionIncidentEntity> entities);

  @IterableMapping(qualifiedByName = "competitionIncidentShallow")
  List<CompetitionIncidentDTO> toDtosShallow(List<CompetitionIncidentEntity> entities);

  List<CompetitionIncidentEntity> toEntities(List<CompetitionIncidentDTO> dtos);
}
