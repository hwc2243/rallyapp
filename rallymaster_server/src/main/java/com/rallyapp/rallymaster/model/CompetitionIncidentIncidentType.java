package com.rallyapp.rallymaster.model;

import java.util.stream.Stream;

public enum CompetitionIncidentIncidentType {
  SOS("SOS");

  private final String name;

  private CompetitionIncidentIncidentType(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static CompetitionIncidentIncidentType fromValue(String name) {
    return Stream.of(CompetitionIncidentIncidentType.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
