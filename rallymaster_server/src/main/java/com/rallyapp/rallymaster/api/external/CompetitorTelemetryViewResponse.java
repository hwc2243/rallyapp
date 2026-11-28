package com.rallyapp.rallymaster.api.external;

import java.util.List;

/** Organization-scoped diagnostic telemetry for one registered competitor. */
public record CompetitorTelemetryViewResponse(
    Long entryId,
    Long carNumber,
    Double acquisitionRadiusMeters,
    List<CheckpointTelemetryViewResponse> checkpoints,
    List<CompetitorTelemetryRecordResponse> telemetry) {}
