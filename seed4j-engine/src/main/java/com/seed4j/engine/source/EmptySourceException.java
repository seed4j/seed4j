package com.seed4j.engine.source;

import com.seed4j.api.error.Seed4JException;

class EmptySourceException extends Seed4JException {

  public EmptySourceException(String source) {
    super(
      technical(SourcesErrorKey.EMPTY_SOURCE)
        .message("Module source %s declares no module nor dependencies versions".formatted(source))
        .addParameter("source", source)
    );
  }
}
