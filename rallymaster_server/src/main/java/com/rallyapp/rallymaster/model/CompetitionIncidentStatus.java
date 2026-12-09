package com.rallyapp.rallymaster.model;

import java.util.stream.Stream;

public enum CompetitionIncidentStatus {
  ACTIVE("ACTIVE"),
  ACKNOWLEDGED("ACKNOWLEDGED"),
  RESOLVED("RESOLVED");

  private final String name;

  private CompetitionIncidentStatus(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static CompetitionIncidentStatus fromValue(String name) {
    return Stream.of(CompetitionIncidentStatus.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
