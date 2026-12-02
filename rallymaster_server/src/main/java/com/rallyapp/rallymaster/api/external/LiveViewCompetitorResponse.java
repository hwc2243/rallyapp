package com.rallyapp.rallymaster.api.external;
public record LiveViewCompetitorResponse(Long carNumber, String driverLastName, String navigatorLastName,
    Long recordedAtEpochMillis, Double latitude, Double longitude, Double heading, Double speed, Double accuracy) {}
