package com.rallyapp.rallymaster.persistence;

import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.persistence.base.BaseRallyEntryPersistence;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RallyEntryPersistence extends BaseRallyEntryPersistence<RallyEntryEntity,Long>
{
	/**
	 * The current route registration remains authoritative.  This lookup is
	 * intentionally separate so a device registering for a later route in the
	 * same multi-day rally can reuse its previous team details as form defaults.
	 */
	@Query("select entry from RallyEntry entry where entry.rally.id = :rallyId "
		+ "and entry.primaryDeviceId = :deviceId "
		+ "order by entry.route.carZeroStartEpochMillis desc, entry.id desc")
	List<RallyEntryEntity> findByRallyAndPrimaryDeviceIdNewestFirst(
		@Param("rallyId") Long rallyId,
		@Param("deviceId") String deviceId);

	@Query("select entry from RallyEntry entry where entry.organizationId = :organizationId "
		+ "and entry.route.id = :routeId")
	List<RallyEntryEntity> findByOrganizationIdAndRoute_Id(
		@Param("organizationId") Long organizationId,
		@Param("routeId") Long routeId);

	@Query("select entry from RallyEntry entry where entry.route.id = :routeId "
		+ "and entry.primaryDeviceId = :deviceId")
	RallyEntryEntity findFirstByRouteAndPrimaryDeviceId(
		@Param("routeId") Long routeId,
		@Param("deviceId") String deviceId);

	@Query("select entry from RallyEntry entry where entry.route.id = :routeId "
		+ "and entry.backupDeviceId = :deviceId")
	RallyEntryEntity findFirstByRouteAndBackupDeviceId(
		@Param("routeId") Long routeId,
		@Param("deviceId") String deviceId);
} 
