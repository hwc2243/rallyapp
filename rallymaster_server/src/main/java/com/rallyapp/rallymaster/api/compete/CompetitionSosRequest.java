package com.rallyapp.rallymaster.api.compete;

/** Idempotent emergency-assistance request submitted by a primary device. */
public record CompetitionSosRequest(
    String incidentId,
    long occurredAtEpochMillis,
    String message,
    double latitude,
    double longitude) {}
