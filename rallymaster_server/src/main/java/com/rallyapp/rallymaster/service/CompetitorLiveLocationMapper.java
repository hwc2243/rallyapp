package com.rallyapp.rallymaster.service;



import com.rallyapp.rallymaster.dto.CompetitorLiveLocationDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.entity.CompetitorLiveLocationEntity;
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
public interface CompetitorLiveLocationMapper {

  @Named("competitorLiveLocationDefault")
  CompetitorLiveLocationDTO toDto(CompetitorLiveLocationEntity entity);

  @Named("competitorLiveLocationShallow")
  CompetitorLiveLocationDTO toDtoShallow(CompetitorLiveLocationEntity entity);



  @Mapping(target = "rallyEntry", ignore = true)
  @Mapping(target = "route", ignore = true)
  CompetitorLiveLocationEntity toEntity(CompetitorLiveLocationDTO dto);

  @IterableMapping(qualifiedByName = "competitorLiveLocationDefault")
  List<CompetitorLiveLocationDTO> toDtos(List<CompetitorLiveLocationEntity> entities);

  @IterableMapping(qualifiedByName = "competitorLiveLocationShallow")
  List<CompetitorLiveLocationDTO> toDtosShallow(List<CompetitorLiveLocationEntity> entities);

  List<CompetitorLiveLocationEntity> toEntities(List<CompetitorLiveLocationDTO> dtos);
}
