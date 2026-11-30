package com.rallyapp.rallymaster.model;

import java.util.stream.Stream;

public enum RouteCheckpointDispositionDisposition {
  ACTIVE("ACTIVE"),
  DROPPED("DROPPED");

  private final String name;

  private RouteCheckpointDispositionDisposition(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static RouteCheckpointDispositionDisposition fromValue(String name) {
    return Stream.of(RouteCheckpointDispositionDisposition.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
