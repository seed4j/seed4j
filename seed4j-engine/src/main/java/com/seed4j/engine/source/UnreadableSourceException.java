package com.seed4j.engine.source;

import com.seed4j.api.error.Seed4JException;

class UnreadableSourceException extends Seed4JException {

  public UnreadableSourceException(String source, Throwable cause) {
    super(
      technical(SourcesErrorKey.UNREADABLE_SOURCE)
        .message("Can't read the providers of module source %s: %s".formatted(source, cause.getMessage()))
        .cause(cause)
        .addParameter("source", source)
    );
  }
}
