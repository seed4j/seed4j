package com.seed4j.engine.source;

import com.seed4j.engine.Seed4JSourceException;

class EmptySourceException extends Seed4JSourceException {

  public EmptySourceException(String source) {
    super(
      technical(SourcesErrorKey.EMPTY_SOURCE)
        .message("Module source %s declares no module nor dependencies versions".formatted(source))
        .addParameter("source", source)
    );
  }
}
