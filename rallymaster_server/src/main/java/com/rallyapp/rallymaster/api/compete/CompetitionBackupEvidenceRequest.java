package com.rallyapp.rallymaster.api.compete;

/** Review-only checkpoint evidence uploaded by a paired backup device. */
public record CompetitionBackupEvidenceRequest(
    String submissionId, Long checkpointId, Long actualArrivalEpochMillis,
    Long primaryAppliedTaMillis, Long clientPoints) {}
