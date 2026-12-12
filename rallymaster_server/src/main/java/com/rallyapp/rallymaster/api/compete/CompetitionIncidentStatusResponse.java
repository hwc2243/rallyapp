package com.rallyapp.rallymaster.api.compete;
public record CompetitionIncidentStatusResponse(Long incidentId, String status,
    String acknowledgementMessage, String resolutionMessage,
    Long acknowledgedAtEpochMillis, Long resolvedAtEpochMillis,
    Long competitorConfirmedAtEpochMillis) {}
