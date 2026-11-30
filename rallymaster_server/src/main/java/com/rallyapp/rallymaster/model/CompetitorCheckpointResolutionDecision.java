package com.rallyapp.rallymaster.model;

import java.util.stream.Stream;

public enum CompetitorCheckpointResolutionDecision {
  ACCEPT_SERVER("ACCEPT_SERVER"),
  ACCEPT_COMPETITOR("ACCEPT_COMPETITOR"),
  ACCEPT_BACKUP("ACCEPT_BACKUP"),
  MANUAL_OVERRIDE("MANUAL_OVERRIDE"),
  EXCLUDE("EXCLUDE");

  private final String name;

  private CompetitorCheckpointResolutionDecision(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static CompetitorCheckpointResolutionDecision fromValue(String name) {
    return Stream.of(CompetitorCheckpointResolutionDecision.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
