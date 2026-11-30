package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.entity.CompetitionDeviceCredentialEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CompetitionDeviceCredentialDeviceRole;
import com.rallyapp.rallymaster.model.RouteStatus;
import com.rallyapp.rallymaster.persistence.CompetitionDeviceCredentialPersistence;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Issues and verifies opaque, route-bound competition device credentials. */
@Service
public class CompetitionDeviceCredentialAuthority {
  private static final SecureRandom RANDOM = new SecureRandom();
  private final CompetitionDeviceCredentialPersistence credentials;
  private final PasswordEncoder passwordEncoder;

  public CompetitionDeviceCredentialAuthority(
      CompetitionDeviceCredentialPersistence credentials, PasswordEncoder passwordEncoder) {
    this.credentials = credentials;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public String issue(RallyEntryEntity entry, CompetitionDeviceCredentialDeviceRole role) {
    if (entry == null || entry.getRoute() == null || entry.getOrganizationId() == null) {
      throw new CompetitionAuthenticationException();
    }
    String credentialId = randomToken(12);
    String secret = randomToken(32);
    CompetitionDeviceCredentialEntity credential = new CompetitionDeviceCredentialEntity();
    credential.setCredentialId(credentialId);
    credential.setSecretHash(passwordEncoder.encode(secret));
    credential.setDeviceRole(role);
    credential.setIssuedAt(now());
    credential.setOrganizationId(entry.getOrganizationId());
    credential.setRallyEntry(entry);
    credential.setRoute(entry.getRoute());
    credentials.save(credential);
    return "cdev_" + credentialId + "." + secret;
  }

  @Transactional
  public RallyEntryEntity authorize(String authorization, Long routeId, boolean primaryRequired) {
    if (routeId == null || authorization == null || !authorization.startsWith("Bearer ")) {
      throw new CompetitionAuthenticationException();
    }
    String[] parts = authorization.substring("Bearer ".length()).split("\\.", 2);
    if (parts.length != 2 || !parts[0].startsWith("cdev_") || parts[1].isBlank()) {
      throw new CompetitionAuthenticationException();
    }
    CompetitionDeviceCredentialEntity credential = credentials
        .findFirstByCredentialId(parts[0].substring("cdev_".length()));
    if (credential == null || credential.getRevokedAt() != null
        || !passwordEncoder.matches(parts[1], credential.getSecretHash())
        || credential.getRoute() == null || !routeId.equals(credential.getRoute().getId())
        || credential.getRallyEntry() == null
        || credential.getRoute().getStatus() != RouteStatus.ACTIVE
        || (primaryRequired
            && credential.getDeviceRole() != CompetitionDeviceCredentialDeviceRole.PRIMARY)) {
      throw new CompetitionAuthenticationException();
    }
    credential.setLastUsedAt(now());
    return credential.getRallyEntry();
  }

  @Transactional
  public void revokeForEntry(RallyEntryEntity entry) {
    if (entry == null || entry.getOrganizationId() == null || entry.getId() == null) return;
    for (CompetitionDeviceCredentialEntity credential : credentials
        .findByOrganizationIdAndRallyEntry_Id(entry.getOrganizationId(), entry.getId())) {
      if (credential.getRevokedAt() == null) credential.setRevokedAt(now());
    }
  }

  @Transactional
  public void revoke(RallyEntryEntity entry, CompetitionDeviceCredentialDeviceRole role) {
    if (entry == null || entry.getOrganizationId() == null || entry.getId() == null) return;
    for (CompetitionDeviceCredentialEntity credential : credentials
        .findByOrganizationIdAndRallyEntry_Id(entry.getOrganizationId(), entry.getId())) {
      if (credential.getRevokedAt() == null && credential.getDeviceRole() == role) {
        credential.setRevokedAt(now());
      }
    }
  }

  private static String randomToken(int bytes) {
    byte[] value = new byte[bytes];
    RANDOM.nextBytes(value);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
  }

  private static LocalDateTime now() {
    return LocalDateTime.now(ZoneOffset.UTC);
  }
}
