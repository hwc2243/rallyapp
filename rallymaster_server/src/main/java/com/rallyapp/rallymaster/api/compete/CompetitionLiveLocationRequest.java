package com.rallyapp.rallymaster.api.compete;

/** Latest primary-device position for the organizer Live view. */
public record CompetitionLiveLocationRequest(
    long recordedAtEpochMillis, double latitude, double longitude,
    Double heading, Double speed, Double accuracy) {}
