package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.compete.CompetitionBackupPairingRequest;
import com.rallyapp.rallymaster.api.compete.CompetitionBackupPairingResponse;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.model.RouteStatus;
import com.rallyapp.rallymaster.persistence.RallyEntryPersistence;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creates and redeems a short-lived, one-time link from a primary to backup device. */
@Service
public class CompetitionBackupPairingService {
  private static final Duration PAIRING_LIFETIME = Duration.ofMinutes(10);
  private final RallyEntryPersistence entries;
  private final SecureRandom random = new SecureRandom();
  private final ConcurrentHashMap<String, PendingPairing> pending = new ConcurrentHashMap<>();

  public CompetitionBackupPairingService(RallyEntryPersistence entries) {
    this.entries = entries;
  }

  @Transactional(readOnly = true)
  public CompetitionBackupPairingResponse create(Long entryId, String primaryDeviceId) {
    RallyEntryEntity entry = primaryEntry(entryId, primaryDeviceId);
    if (entry.getBackupDeviceId() != null && !entry.getBackupDeviceId().isBlank()) {
      throw new CompetitionRegistrationException("A backup device is already paired to this team.");
    }
    Instant expiresAt = Instant.now().plus(PAIRING_LIFETIME);
    String code = newCode();
    pending.put(code, new PendingPairing(entry.getId(), expiresAt));
    return response(entry, code, expiresAt);
  }

  @Transactional
  public CompetitionBackupPairingResponse redeem(CompetitionBackupPairingRequest request) {
    if (request == null || blank(request.pairingCode()) || blank(request.deviceId())) {
      throw new CompetitionRegistrationException("A pairing code and device identifier are required.");
    }
    PendingPairing claim = pending.remove(request.pairingCode());
    if (claim == null || Instant.now().isAfter(claim.expiresAt())) {
      throw new CompetitionRegistrationException("This backup pairing code has expired or was already used.");
    }
    RallyEntryEntity entry = entries.findById(claim.entryId())
        .orElseThrow(() -> new CompetitionRegistrationException("The team registration is unavailable."));
    if (entry.getRoute() == null || entry.getRoute().getStatus() != RouteStatus.ACTIVE) {
      throw new CompetitionRegistrationException("The selected route is unavailable.");
    }
    if (entry.getBackupDeviceId() != null && !entry.getBackupDeviceId().isBlank()) {
      throw new CompetitionRegistrationException("A backup device is already paired to this team.");
    }
    if (request.deviceId().equals(entry.getPrimaryDeviceId())
        || entries.findFirstByRouteAndBackupDeviceId(entry.getRoute().getId(), request.deviceId()) != null
        || entries.findFirstByRouteAndPrimaryDeviceId(entry.getRoute().getId(), request.deviceId()) != null) {
      throw new CompetitionRegistrationException("This device is already registered for this route.");
    }
    entry.setBackupDeviceId(request.deviceId().trim());
    entries.save(entry);
    return response(entry, null, null);
  }

  /**
   * Removes the current backup association so the primary device can pair a
   * replacement. The old backup can no longer obtain the route package after
   * this succeeds. Pairing codes issued before the replacement are revoked.
   */
  @Transactional
  public void remove(Long entryId, String primaryDeviceId) {
    RallyEntryEntity entry = primaryEntry(entryId, primaryDeviceId);
    entry.setBackupDeviceId(null);
    entries.save(entry);
    pending.entrySet().removeIf(candidate -> candidate.getValue().entryId().equals(entry.getId()));
  }

  private RallyEntryEntity primaryEntry(Long entryId, String deviceId) {
    if (entryId == null || blank(deviceId)) throw new CompetitionAuthenticationException();
    RallyEntryEntity entry = entries.findById(entryId).orElseThrow(CompetitionAuthenticationException::new);
    if (entry.getRoute() == null || entry.getRoute().getStatus() != RouteStatus.ACTIVE
        || !deviceId.equals(entry.getPrimaryDeviceId())) {
      throw new CompetitionAuthenticationException();
    }
    return entry;
  }

  private CompetitionBackupPairingResponse response(RallyEntryEntity entry, String code, Instant expiresAt) {
    return new CompetitionBackupPairingResponse(
        entry.getId(), entry.getRally().getId(), entry.getRally().getName(),
        entry.getRally().getDate() == null ? null : entry.getRally().getDate().toString(),
        entry.getRoute().getId(), entry.getRoute().getName(), entry.getCarNumber(),
        entry.getDriverFirstName(), entry.getDriverLastName(), entry.getNavigatorFirstName(),
        entry.getNavigatorLastName(), entry.getRoute().getCarZeroStartEpochMillis(),
        code,
        expiresAt == null ? null : expiresAt.toEpochMilli());
  }

  private String newCode() {
    byte[] bytes = new byte[24];
    random.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  private static boolean blank(String value) { return value == null || value.isBlank(); }
  private record PendingPairing(Long entryId, Instant expiresAt) { }
}
