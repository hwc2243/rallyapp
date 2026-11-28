package com.rallyapp.rallymaster.model;

import java.util.stream.Stream;

public enum CompetitorCheckpointResultServerResult {
  EARLY("EARLY"),
  LATE("LATE"),
  ON_TIME("ON_TIME");

  private final String name;

  private CompetitorCheckpointResultServerResult(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static CompetitorCheckpointResultServerResult fromValue(String name) {
    return Stream.of(CompetitorCheckpointResultServerResult.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
