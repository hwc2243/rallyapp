package com.rallyapp.rallymaster.api.external;

/** A GPS point retained as diagnostic evidence for one checkpoint intercept. */
public record CompetitorTelemetrySampleResponse(
    Double latitude,
    Double longitude,
    Double heading,
    Double speed,
    Double accuracy,
    String capturedAt) {}
