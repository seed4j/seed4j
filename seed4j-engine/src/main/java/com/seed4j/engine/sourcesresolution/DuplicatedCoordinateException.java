package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourceException;

class DuplicatedCoordinateException extends Seed4JSourceException {

  public DuplicatedCoordinateException(MavenSource source) {
    super(
      technical(SourcesResolutionErrorKey.DUPLICATED_SOURCE)
        .message("Module source %s is declared several times".formatted(source))
        .addParameter("source", source.toString())
    );
  }
}
