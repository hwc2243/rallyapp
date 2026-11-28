package com.rallyapp.rallymaster.service;



import com.rallyapp.rallymaster.dto.CompetitorTimeAllowanceDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.entity.CompetitorTimeAllowanceEntity;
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
public interface CompetitorTimeAllowanceMapper {

  @Named("competitorTimeAllowanceDefault")
  CompetitorTimeAllowanceDTO toDto(CompetitorTimeAllowanceEntity entity);

  @Named("competitorTimeAllowanceShallow")
  CompetitorTimeAllowanceDTO toDtoShallow(CompetitorTimeAllowanceEntity entity);



  @Mapping(target = "rallyEntry", ignore = true)
  @Mapping(target = "route", ignore = true)
  CompetitorTimeAllowanceEntity toEntity(CompetitorTimeAllowanceDTO dto);

  @IterableMapping(qualifiedByName = "competitorTimeAllowanceDefault")
  List<CompetitorTimeAllowanceDTO> toDtos(List<CompetitorTimeAllowanceEntity> entities);

  @IterableMapping(qualifiedByName = "competitorTimeAllowanceShallow")
  List<CompetitorTimeAllowanceDTO> toDtosShallow(List<CompetitorTimeAllowanceEntity> entities);

  List<CompetitorTimeAllowanceEntity> toEntities(List<CompetitorTimeAllowanceDTO> dtos);
}
