package com.seed4j.engine.source;

import com.seed4j.api.error.GeneratorException;
import java.nio.file.Path;

class UnknownSourcePathException extends GeneratorException {

  public UnknownSourcePathException(Path path) {
    super(
      technical(SourcesErrorKey.UNKNOWN_SOURCE_PATH)
        .message("Module source path %s does not exist".formatted(path))
        .addParameter("path", path.toString())
    );
  }
}
