package com.rallyapp.rallymaster.api.external;

/** Per-team delivery state for an organizer-created alert. */
public record CompetitionAlertRecipientResponse(Long rallyEntryId, Long carNumber,
    String driverLastName, String navigatorLastName, String status,
    Long deliveredAtEpochMillis, Long acknowledgedAtEpochMillis) {}
