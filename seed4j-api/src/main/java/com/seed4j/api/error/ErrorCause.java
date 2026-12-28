package com.seed4j.api.error;

/**
 * What caused a {@link GeneratorException}: the user sees a technical error as a failure of Seed4J, and a user input
 * error as a mistake to fix in their request.
 */
public enum ErrorCause {
  /** A failure of Seed4J or of a module: the cause of an exception that does not give one. */
  TECHNICAL,
  /** An input given by the user is not valid. */
  USER_INPUT,
}
