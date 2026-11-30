package com.rallyapp.rallymaster.api.compete;

/** Non-sensitive confirmation retained by the primary competitor device. */
public record CompetitionRegistrationResponse(
    Long entryId,
    Long rallyId,
    Long routeId,
    Long carNumber,
    String deviceRole,
    String driverFirstName,
    String driverLastName,
    String navigatorFirstName,
    String navigatorLastName,
    Long rallyStartEpochMillis,
    String deviceCredential) {
}
