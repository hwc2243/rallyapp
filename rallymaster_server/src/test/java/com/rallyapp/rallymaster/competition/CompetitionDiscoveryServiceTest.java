package com.rallyapp.rallymaster.competition;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.rallyapp.rallymaster.entity.RallyConfigurationEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;

class CompetitionDiscoveryServiceTest {

  @Test
  void discoversTheSecondDayOfAMultiDayRallyUsingTheRouteStartDate() {
    ZoneId eastern = ZoneId.of("America/New_York");
    RouteEntity dayTwoRoute = new RouteEntity();
    dayTwoRoute.setTimeZone(eastern.getId());
    dayTwoRoute.setCarZeroStartEpochMillis(ZonedDateTime.of(
        2026, 11, 29, 8, 0, 0, 0, eastern).toInstant().toEpochMilli());

    // The rally itself may have begun on November 28. Discovery must use the
    // route's scheduled start, so competitors can find day two on November 29.
    assertTrue(CompetitionDiscoveryService.isScheduledOn(
        dayTwoRoute, new RallyConfigurationEntity(), LocalDate.of(2026, 11, 29)));
    assertFalse(CompetitionDiscoveryService.isScheduledOn(
        dayTwoRoute, new RallyConfigurationEntity(), LocalDate.of(2026, 11, 28)));
  }

  @Test
  void fallsBackToTheRallyTimeZoneWhenTheRouteDoesNotSpecifyOne() {
    ZoneId eastern = ZoneId.of("America/New_York");
    RouteEntity route = new RouteEntity();
    route.setCarZeroStartEpochMillis(ZonedDateTime.of(
        2026, 11, 29, 0, 30, 0, 0, eastern).toInstant().toEpochMilli());
    RallyConfigurationEntity configuration = new RallyConfigurationEntity();
    configuration.setTimeZone(eastern.getId());

    assertTrue(CompetitionDiscoveryService.isScheduledOn(
        route, configuration, LocalDate.of(2026, 11, 29)));
  }
}
