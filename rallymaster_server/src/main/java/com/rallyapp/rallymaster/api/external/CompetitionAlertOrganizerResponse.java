package com.rallyapp.rallymaster.api.external;

import java.util.List;

/** Alert summary used by organizer live operations views. */
public record CompetitionAlertOrganizerResponse(Long id, String alertType, String status,
    String message, Long createdAtEpochMillis, int recipientCount,
    int acknowledgedCount, List<CompetitionAlertRecipientResponse> recipients) {}
