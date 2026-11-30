package com.rallyapp.rallymaster.model;

import java.util.stream.Stream;

public enum CompetitionDeviceCredentialDeviceRole {
  PRIMARY("PRIMARY"),
  BACKUP("BACKUP");

  private final String name;

  private CompetitionDeviceCredentialDeviceRole(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static CompetitionDeviceCredentialDeviceRole fromValue(String name) {
    return Stream.of(CompetitionDeviceCredentialDeviceRole.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
