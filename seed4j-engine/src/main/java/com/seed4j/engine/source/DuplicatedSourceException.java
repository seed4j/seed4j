package com.seed4j.engine.source;

import com.seed4j.api.error.GeneratorException;
import java.nio.file.Path;

class DuplicatedSourceException extends GeneratorException {

  public DuplicatedSourceException(Path location) {
    super(
      technical(SourcesErrorKey.DUPLICATED_SOURCE)
        .message("Module source %s is declared several times".formatted(location))
        .addParameter("source", location.toString())
    );
  }
}
