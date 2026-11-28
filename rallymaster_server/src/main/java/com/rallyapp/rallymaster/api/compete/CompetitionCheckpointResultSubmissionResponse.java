package com.rallyapp.rallymaster.api.compete;

/** Server comparison of a client checkpoint score claim. */
public record CompetitionCheckpointResultSubmissionResponse(
    Long resultId,
    Long checkpointId,
    String status,
    Long clientPoints,
    Long serverPoints,
    Long clientVarianceMillis,
    Long serverVarianceMillis,
    Long serverExpectedArrivalEpochMillis) {}
