package com.rallyapp.rallymaster.api.compete;

/** Active alert delivered to a primary competition device. */
public record CompetitionAlertDeviceResponse(Long id, String alertType, String message,
    Long createdAtEpochMillis, boolean acknowledgementRequired,
    Long acknowledgedAtEpochMillis) {}
