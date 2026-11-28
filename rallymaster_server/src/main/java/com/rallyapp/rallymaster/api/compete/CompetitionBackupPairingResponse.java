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
    String pairingCode,
    Long expiresAtEpochMillis) {
}
