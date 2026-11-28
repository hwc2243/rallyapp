package com.rallyapp.rallymaster.api.external;

/** Server calculation or progress receipt retained for one completed checkpoint. */
public record CompetitionCheckpointResultViewResponse(
    Long resultId,
    Long checkpointId,
    Long checkpointNumber,
    String checkpointType,
    Long clientActualArrivalEpochMillis,
    Long serverExpectedArrivalEpochMillis,
    Long clientPoints,
    Long serverPoints,
    String clientResult,
    String serverResult,
    String status,
    String resolutionDecision,
    Long finalPoints,
    String finalResult,
    String resolutionReason) {}
