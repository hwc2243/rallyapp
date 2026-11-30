package com.rallyapp.rallymaster.api.compete;

/** Non-sensitive data encoded into a short-lived backup-device pairing QR code. */
public record CompetitionBackupPairingResponse(
    Long entryId,
    Long rallyId,
    String rallyName,
    String rallyDate,
    Long routeId,
    String routeName,
    Long carNumber,
    String driverFirstName,
    String driverLastName,
    String navigatorFirstName,
    String navigatorLastName,
    Long rallyStartEpochMillis,
    String pairingCode,
    Long expiresAtEpochMillis,
    String deviceCredential) {
}
