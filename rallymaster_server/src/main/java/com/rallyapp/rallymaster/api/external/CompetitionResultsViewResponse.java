package com.rallyapp.rallymaster.api.external;

import java.util.List;

/** Rallymaster-facing, server-authoritative results currently received for a route. */
public record CompetitionResultsViewResponse(
    Long routeId,
    List<CompetitionResultCompetitorResponse> competitors) {}
