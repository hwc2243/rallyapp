package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.compete.CompetitionRegistrationRequest;
import com.rallyapp.rallymaster.api.compete.CompetitionRegistrationResponse;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.RouteStatus;
import com.rallyapp.rallymaster.persistence.RallyEntryPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorCheckpointResultPersistence;
import com.rallyapp.rallymaster.persistence.RoutePersistence;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creates one official, primary-device entry for a competitor team. */
@Service
public class CompetitionRegistrationService {
  private final CompetitionAuthenticationService authenticationService;
  private final RallyEntryPersistence rallyEntryPersistence;
  private final RoutePersistence routePersistence;
  private final CompetitorCheckpointResultPersistence results;
  private final CompetitionDeviceCredentialAuthority credentialAuthority;

  public CompetitionRegistrationService(
      CompetitionAuthenticationService authenticationService,
      RallyEntryPersistence rallyEntryPersistence,
      RoutePersistence routePersistence,
      CompetitorCheckpointResultPersistence results,
      CompetitionDeviceCredentialAuthority credentialAuthority) {
    this.authenticationService = authenticationService;
    this.rallyEntryPersistence = rallyEntryPersistence;
    this.routePersistence = routePersistence;
    this.results = results;
    this.credentialAuthority = credentialAuthority;
  }

  @Transactional
  public CompetitionRegistrationResponse register(CompetitionRegistrationRequest request) {
    validate(request);
    RouteEntity route = routePersistence.findById(request.routeId())
        .orElseThrow(() -> new CompetitionRegistrationException("The selected route is unavailable."));
    if (route.getStatus() != RouteStatus.ACTIVE || route.getRally() == null
        || !request.rallyId().equals(route.getRally().getId())) {
      throw new CompetitionRegistrationException("The selected route is unavailable.");
    }
    Long organizationId = route.getOrganizationId();
    if (organizationId == null) {
      throw new CompetitionRegistrationException("The selected route is unavailable.");
    }
    if (rallyEntryPersistence.findFirstByOrganizationIdAndRouteIdAndCarNumber(
        organizationId, request.routeId(), request.carNumber()) != null) {
      throw new CompetitionRegistrationException("That car number is already registered for this route.");
    }
    if (rallyEntryPersistence.findFirstByOrganizationIdAndRouteIdAndPrimaryDeviceId(
        organizationId, request.routeId(), request.deviceId()) != null) {
      throw new CompetitionRegistrationException("This device is already registered for this route.");
    }

    // Consumed only as part of this transaction; an invalid/duplicate entry rolls
    // back consumption so the competitor can correct the form and retry.
    authenticationService.consumeRegistrationToken(request.rallyId(), request.registrationToken());

    RallyEntryEntity entry = new RallyEntryEntity();
    entry.setRally(route.getRally());
    entry.setRoute(route);
    entry.setOrganizationId(organizationId);
    entry.setDriverFirstName(trim(request.driverFirstName()));
    entry.setDriverLastName(trim(request.driverLastName()));
    entry.setNavigatorFirstName(trim(request.navigatorFirstName()));
    entry.setNavigatorLastName(trim(request.navigatorLastName()));
    entry.setCarNumber(request.carNumber());
    entry.setPrimaryDeviceId(trim(request.deviceId()));
    try {
      entry = rallyEntryPersistence.saveAndFlush(entry);
    } catch (DataIntegrityViolationException ex) {
      throw new CompetitionRegistrationException(
          "That car number or device is already registered for this route.");
    }
    return response(entry, "PRIMARY", credentialAuthority.issue(
        entry, com.rallyapp.rallymaster.model.CompetitionDeviceCredentialDeviceRole.PRIMARY));
  }

  @Transactional
  public void reregister(Long entryId, String deviceId) {
    if (entryId == null || isBlank(deviceId)) throw new CompetitionAuthenticationException();
    RallyEntryEntity entry = rallyEntryPersistence.findById(entryId)
        .orElseThrow(CompetitionAuthenticationException::new);
    if (!deviceId.equals(entry.getPrimaryDeviceId())) throw new CompetitionAuthenticationException();
    if (results.existsByOrganizationIdAndRallyEntryId(entry.getOrganizationId(), entry.getId())) {
      throw new CompetitionRegistrationException(
          "This team already has submitted checkpoint results and cannot be re-registered.");
    }
    credentialAuthority.revokeForEntry(entry);
    rallyEntryPersistence.delete(entry);
  }

  public static CompetitionRegistrationResponse response(RallyEntryEntity entry, String deviceRole) {
    return response(entry, deviceRole, null);
  }

  public static CompetitionRegistrationResponse response(
      RallyEntryEntity entry, String deviceRole, String deviceCredential) {
    return new CompetitionRegistrationResponse(
        entry.getId(), entry.getRally().getId(), entry.getRoute().getId(), entry.getCarNumber(),
        deviceRole, entry.getDriverFirstName(), entry.getDriverLastName(),
        entry.getNavigatorFirstName(), entry.getNavigatorLastName(),
        entry.getRoute().getCarZeroStartEpochMillis(), deviceCredential);
  }

  private static void validate(CompetitionRegistrationRequest request) {
    if (request == null || request.rallyId() == null || request.routeId() == null
        || request.carNumber() == null || request.carNumber() < 1
        || isBlank(request.registrationToken()) || isBlank(request.deviceId())
        || isBlank(request.driverFirstName()) || isBlank(request.driverLastName())
        || isBlank(request.navigatorFirstName()) || isBlank(request.navigatorLastName())) {
      throw new CompetitionRegistrationException("Complete team details and a positive car number are required.");
    }
    if (request.deviceId().trim().length() > 128) {
      throw new CompetitionRegistrationException("The device identifier is invalid.");
    }
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

  private static String trim(String value) {
    return value.trim();
  }
}
