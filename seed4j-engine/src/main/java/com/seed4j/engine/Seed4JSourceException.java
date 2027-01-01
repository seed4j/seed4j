package com.seed4j.engine;

import com.seed4j.api.error.Seed4JException;

/**
 * The declared module sources can't be used: a source is invalid, missing, unresolvable, incompatible with the seed4j-api
 * of the application, or the modules they provide don't form a valid catalog. The message says which source and why, so
 * that the person who declared the sources can fix them; any other exception of the engine is a bug.
 */
public class Seed4JSourceException extends Seed4JException {

  protected Seed4JSourceException(Seed4JExceptionBuilder builder) {
    super(builder);
  }
}
