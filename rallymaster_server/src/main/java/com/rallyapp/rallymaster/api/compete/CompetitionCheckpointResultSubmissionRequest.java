package com.rallyapp.rallymaster.api.compete;

import java.time.Instant;

/** Client claim for one final, scored checkpoint crossing. */
public record CompetitionCheckpointResultSubmissionRequest(
    String submissionId,
    Long checkpointId,
    Instant actualArrival,
    Long timingPlanVersion,
    String calculationVersion,
    Long clientExpectedArrivalEpochMillis,
    Long clientAppliedTaMillis,
    Long clientVarianceMillis,
    Long clientPoints,
    String clientResult) {}
