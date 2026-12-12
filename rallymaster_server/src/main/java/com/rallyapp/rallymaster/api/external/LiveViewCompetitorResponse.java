package com.rallyapp.rallymaster.api.external;
import java.util.List;
public record LiveViewCompetitorResponse(Long carNumber, String driverLastName, String navigatorLastName,
    Long recordedAtEpochMillis, Double latitude, Double longitude, Double heading, Double speed, Double accuracy,
    long provisionalScore, long officialScore, String latestStatus, List<String> completedCheckpoints,
    Long activeSosId, String activeSosMessage, Long activeSosOccurredAtEpochMillis,
    String sosStatus) {}
