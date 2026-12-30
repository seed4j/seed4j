package com.seed4j.engine.source;

import com.seed4j.api.error.GeneratorException;

class DuplicatedSourceException extends GeneratorException {

  public DuplicatedSourceException(String source) {
    super(
      technical(SourcesErrorKey.DUPLICATED_SOURCE)
        .message("Module source %s is declared several times".formatted(source))
        .addParameter("source", source)
    );
  }
}
