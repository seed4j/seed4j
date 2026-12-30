package com.seed4j.engine.source;

import com.seed4j.api.error.GeneratorException;

class EmptySourceException extends GeneratorException {

  public EmptySourceException(String source) {
    super(
      technical(SourcesErrorKey.EMPTY_SOURCE)
        .message("Module source %s declares no module nor dependencies versions".formatted(source))
        .addParameter("source", source)
    );
  }
}
