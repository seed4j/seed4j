package com.seed4j.engine.source;

import com.seed4j.engine.Seed4JSourceException;

class UnreadableSourceException extends Seed4JSourceException {

  public UnreadableSourceException(String source, Throwable cause) {
    super(
      technical(SourcesErrorKey.UNREADABLE_SOURCE)
        .message("Can't read the providers of module source %s: %s".formatted(source, cause.getMessage()))
        .cause(cause)
        .addParameter("source", source)
    );
  }
}
