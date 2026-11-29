package com.rallyapp.rallymaster.model;

import java.util.stream.Stream;

public enum RouteInstructionSpeedMode {
  INHERIT("INHERIT"),
  RALLY_SPEED("RALLY_SPEED"),
  CUSTOM("CUSTOM");

  private final String name;

  private RouteInstructionSpeedMode(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static RouteInstructionSpeedMode fromValue(String name) {
    return Stream.of(RouteInstructionSpeedMode.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
