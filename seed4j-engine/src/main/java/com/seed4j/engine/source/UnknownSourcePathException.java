package com.seed4j.engine.source;

import com.seed4j.engine.Seed4JSourceException;
import java.nio.file.Path;

class UnknownSourcePathException extends Seed4JSourceException {

  public UnknownSourcePathException(Path path) {
    super(
      technical(SourcesErrorKey.UNKNOWN_SOURCE_PATH)
        .message("Module source path %s does not exist".formatted(path))
        .addParameter("path", path.toString())
    );
  }
}
