package com.rallyapp.rallymaster.model;

import java.util.stream.Stream;

public enum CompetitionAlertAlertType {
  INFORMATION("INFORMATION"),
  WARNING("WARNING"),
  EMERGENCY("EMERGENCY");

  private final String name;

  private CompetitionAlertAlertType(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static CompetitionAlertAlertType fromValue(String name) {
    return Stream.of(CompetitionAlertAlertType.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
