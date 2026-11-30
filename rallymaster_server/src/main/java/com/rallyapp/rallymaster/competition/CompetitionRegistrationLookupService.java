package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.compete.CompetitionRegistrationResponse;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.RouteStatus;
import com.rallyapp.rallymaster.model.CompetitionDeviceCredentialDeviceRole;
import com.rallyapp.rallymaster.persistence.RallyEntryPersistence;
import com.rallyapp.rallymaster.persistence.RoutePersistence;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Resolves an existing primary or paired-backup registration when an app is resumed. */
@Service
public class CompetitionRegistrationLookupService {
  private final RallyEntryPersistence rallyEntryPersistence;
  private final RoutePersistence routePersistence;

  public CompetitionRegistrationLookupService(
      RallyEntryPersistence rallyEntryPersistence,
      RoutePersistence routePersistence) {
    this.rallyEntryPersistence = rallyEntryPersistence;
    this.routePersistence = routePersistence;
  }

  @Transactional(readOnly = true)
  public CompetitionRegistrationResponse find(Long routeId, String deviceId) {
    if (routeId == null || deviceId == null || deviceId.isBlank()) return null;
    RouteEntity route = routePersistence.findById(routeId).orElse(null);
    if (route == null || route.getStatus() != RouteStatus.ACTIVE || route.getRally() == null) {
      return null;
    }
    RallyEntryEntity entry = rallyEntryPersistence.findFirstByRouteAndPrimaryDeviceId(routeId, deviceId);
    String deviceRole = "PRIMARY";
    if (entry == null) {
      entry = rallyEntryPersistence.findFirstByRouteAndBackupDeviceId(routeId, deviceId);
      deviceRole = "BACKUP";
    }
    if (entry == null) return null;
    return CompetitionRegistrationService.response(entry, deviceRole);
  }

  /** Restores a credential for a pre-credential registration without changing its entry or results. */
  @Transactional
  public CompetitionRegistrationResponse recoverCredential(Long routeId, String deviceId,
      CompetitionDeviceCredentialAuthority credentials) {
    CompetitionRegistrationResponse response = find(routeId, deviceId);
    if (response == null) return null;
    RallyEntryEntity entry = "BACKUP".equals(response.deviceRole())
        ? rallyEntryPersistence.findFirstByRouteAndBackupDeviceId(routeId, deviceId)
        : rallyEntryPersistence.findFirstByRouteAndPrimaryDeviceId(routeId, deviceId);
    if (entry == null) return null;
    credentials.revoke(entry, "BACKUP".equals(response.deviceRole())
        ? CompetitionDeviceCredentialDeviceRole.BACKUP : CompetitionDeviceCredentialDeviceRole.PRIMARY);
    return new CompetitionRegistrationResponse(response.entryId(), response.rallyId(), response.routeId(),
        response.carNumber(), response.deviceRole(), response.driverFirstName(), response.driverLastName(),
        response.navigatorFirstName(), response.navigatorLastName(), response.rallyStartEpochMillis(),
        credentials.issue(entry, "BACKUP".equals(response.deviceRole())
            ? CompetitionDeviceCredentialDeviceRole.BACKUP : CompetitionDeviceCredentialDeviceRole.PRIMARY));
  }

  /**
   * Supplies defaults for a new route registration without treating a prior
   * route's entry as the registration for the selected route.
   */
  @Transactional(readOnly = true)
  public CompetitionRegistrationResponse findMostRecentForRally(Long rallyId, String deviceId) {
    if (rallyId == null || deviceId == null || deviceId.isBlank()) return null;
    return rallyEntryPersistence.findByRallyAndPrimaryDeviceIdNewestFirst(rallyId, deviceId)
        .stream()
        .findFirst()
        .map(entry -> CompetitionRegistrationService.response(entry, "PRIMARY"))
        .orElse(null);
  }
}
