package com.rallyapp.rallymaster.api.external;

/** A checkpoint rendered in a competitor telemetry diagnostic view. */
public record CheckpointTelemetryViewResponse(
    Long checkpointId,
    Long checkpointNumber,
    String checkpointType,
    String checkpointName,
    Double latitude,
    Double longitude,
    Integer heading) {}
