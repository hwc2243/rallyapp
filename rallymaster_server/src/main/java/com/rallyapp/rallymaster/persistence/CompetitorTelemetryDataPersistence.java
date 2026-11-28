package com.rallyapp.rallymaster.persistence;

import com.rallyapp.rallymaster.entity.CompetitorTelemetryDataEntity;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitorTelemetryDataPersistence;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CompetitorTelemetryDataPersistence extends BaseCompetitorTelemetryDataPersistence<CompetitorTelemetryDataEntity,Long>
{
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("delete from CompetitorTelemetryData data where data.competitorTelemetry.organizationId = :organizationId "
			+ "and data.competitorTelemetry.rallyEntry.id = :entryId "
			+ "and data.competitorTelemetry.route.id = :routeId")
	int deleteForRouteEntry(@Param("organizationId") Long organizationId,
			@Param("entryId") Long entryId, @Param("routeId") Long routeId);
} 
