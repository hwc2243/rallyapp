package com.rallyapp.rallymaster.api.external;

import java.util.List;

/** Organizer request to broadcast or target an operational route alert. */
public record CompetitionAlertCreateRequest(String alertType, String message,
    List<Long> rallyEntryIds) {}
