package com.seed4j.engine.source;

import com.seed4j.api.error.GeneratorException;
import java.nio.file.Path;

class UnreadableSourceException extends GeneratorException {

  public UnreadableSourceException(Path location, Throwable cause) {
    super(
      technical(SourcesErrorKey.UNREADABLE_SOURCE)
        .message("Can't read the providers of module source %s: %s".formatted(location, cause.getMessage()))
        .cause(cause)
        .addParameter("source", location.toString())
    );
  }
}
