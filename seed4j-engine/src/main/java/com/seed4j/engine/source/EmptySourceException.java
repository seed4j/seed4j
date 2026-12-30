package com.seed4j.engine.source;

import com.seed4j.api.error.GeneratorException;
import java.nio.file.Path;

class EmptySourceException extends GeneratorException {

  public EmptySourceException(Path location) {
    super(
      technical(SourcesErrorKey.EMPTY_SOURCE)
        .message("Module source %s declares no module nor dependencies versions".formatted(location))
        .addParameter("source", location.toString())
    );
  }
}
