package com.rallyapp.rallymaster.model;

import java.util.stream.Stream;

public enum CompetitorCheckpointResultStatus {
  MATCHED("MATCHED"),
  REVIEW_REQUIRED("REVIEW_REQUIRED"),
  REJECTED("REJECTED"),
  OVERRIDDEN("OVERRIDDEN");

  private final String name;

  private CompetitorCheckpointResultStatus(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static CompetitorCheckpointResultStatus fromValue(String name) {
    return Stream.of(CompetitorCheckpointResultStatus.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
