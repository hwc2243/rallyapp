package com.rallyapp.rallymaster.api.external;

/** Organizer-facing active SOS alert for a rally. */
public record ActiveSosResponse(
    Long incidentId,
    Long routeId,
    String routeName,
    Long carNumber,
    String driverLastName,
    String navigatorLastName,
    Long occurredAtEpochMillis,
    String message,
    double latitude,
    double longitude) {}
