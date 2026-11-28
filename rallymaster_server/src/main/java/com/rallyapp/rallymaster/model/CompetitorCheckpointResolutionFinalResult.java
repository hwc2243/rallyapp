package com.rallyapp.rallymaster.model;

import java.util.stream.Stream;

public enum CompetitorCheckpointResolutionFinalResult {
  EARLY("EARLY"),
  LATE("LATE"),
  ON_TIME("ON_TIME"),
  EXCLUDED("EXCLUDED");

  private final String name;

  private CompetitorCheckpointResolutionFinalResult(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static CompetitorCheckpointResolutionFinalResult fromValue(String name) {
    return Stream.of(CompetitorCheckpointResolutionFinalResult.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
