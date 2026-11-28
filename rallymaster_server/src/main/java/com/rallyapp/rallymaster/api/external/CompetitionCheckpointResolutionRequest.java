package com.rallyapp.rallymaster.api.external;

/** RallyMaster's audited decision for one completed timed control. */
public record CompetitionCheckpointResolutionRequest(
    String decision,
    Long manualPoints,
    String manualResult,
    String reason) {}
