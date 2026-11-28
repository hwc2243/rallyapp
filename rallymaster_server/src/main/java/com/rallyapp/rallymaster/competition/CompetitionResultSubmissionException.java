package com.rallyapp.rallymaster.competition;

/** Safe client-facing validation failure for a compete result submission. */
public class CompetitionResultSubmissionException extends RuntimeException {
  public CompetitionResultSubmissionException(String message) { super(message); }
}
