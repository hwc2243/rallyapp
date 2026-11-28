package com.rallyapp.rallymaster.api.external;

import java.util.List;

/** One uploaded checkpoint intercept and its captured GPS samples. */
public record CompetitorTelemetryRecordResponse(
    Long checkpointId,
    String occurredAt,
    Double interceptLatitude,
    Double interceptLongitude,
    Double interceptHeading,
    Double interceptSpeed,
    Double interceptAccuracy,
    Double closestDistanceMeters,
    List<CompetitorTelemetrySampleResponse> samples) {}
