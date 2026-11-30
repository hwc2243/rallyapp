package com.rallyapp.rallymaster.api.external;

/** Audited, route-wide removal of a timed control from official scoring. */
public record CompetitionCheckpointDropRequest(String reason) {}
