package com.rallyapp.rallymaster.model;

import java.util.stream.Stream;

public enum CompetitionAlertStatus {
  ACTIVE("ACTIVE"),
  CANCELLED("CANCELLED"),
  EXPIRED("EXPIRED");

  private final String name;

  private CompetitionAlertStatus(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static CompetitionAlertStatus fromValue(String name) {
    return Stream.of(CompetitionAlertStatus.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
