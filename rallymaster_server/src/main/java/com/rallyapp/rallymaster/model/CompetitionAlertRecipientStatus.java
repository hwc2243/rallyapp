package com.rallyapp.rallymaster.model;

import java.util.stream.Stream;

public enum CompetitionAlertRecipientStatus {
  PENDING("PENDING"),
  ACKNOWLEDGED("ACKNOWLEDGED");

  private final String name;

  private CompetitionAlertRecipientStatus(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  // A static lookup method to find the enum by its name
  public static CompetitionAlertRecipientStatus fromValue(String name) {
    return Stream.of(CompetitionAlertRecipientStatus.values())
        .filter(type -> type.getName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown enum value: " + name));
  }
}
