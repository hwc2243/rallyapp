package com.rallyapp.rallymaster.competition;

import com.rallyapp.rallymaster.api.compete.CompetitionLiveLocationRequest;
import com.rallyapp.rallymaster.entity.CompetitorLiveLocationEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.persistence.CompetitorLiveLocationPersistence;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompetitionLiveLocationService {
  private final CompetitionDeviceCredentialAuthority credentials;
  private final CompetitorLiveLocationPersistence locations;
  public CompetitionLiveLocationService(CompetitionDeviceCredentialAuthority credentials,
      CompetitorLiveLocationPersistence locations) { this.credentials = credentials; this.locations = locations; }

  @Transactional
  public void record(Long routeId, String authorization, CompetitionLiveLocationRequest request) {
    if (request == null || !valid(request.latitude(), -90, 90) || !valid(request.longitude(), -180, 180))
      throw new IllegalArgumentException("A valid location is required.");
    RallyEntryEntity entry = credentials.authorize(authorization, routeId, true);
    CompetitorLiveLocationEntity value = locations.findFirstByOrganizationIdAndRallyEntryIdAndRouteId(
        entry.getOrganizationId(), entry.getId(), routeId);
    if (value == null) value = new CompetitorLiveLocationEntity();
    value.setOrganizationId(entry.getOrganizationId()); value.setRallyEntry(entry); value.setRoute(entry.getRoute());
    value.setRecordedAt(LocalDateTime.ofInstant(Instant.ofEpochMilli(request.recordedAtEpochMillis()), ZoneOffset.UTC));
    value.setLatitude(request.latitude()); value.setLongitude(request.longitude()); value.setHeading(request.heading());
    value.setSpeed(request.speed()); value.setAccuracy(request.accuracy()); locations.save(value);
  }
  private static boolean valid(double value, double min, double max) { return Double.isFinite(value) && value >= min && value <= max; }
}
