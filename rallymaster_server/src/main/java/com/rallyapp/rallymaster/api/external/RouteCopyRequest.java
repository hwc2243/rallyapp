package com.rallyapp.rallymaster.api.external;

/** Editable header values for a new planning-route copy. */
public record RouteCopyRequest(String name, Double defaultSpeed) { }
