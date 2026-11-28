package com.rallyapp.rallymaster.api.compete;

/** One-time QR pairing claim supplied by a backup competitor device. */
public record CompetitionBackupPairingRequest(String pairingCode, String deviceId) {
}
