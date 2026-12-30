package com.seed4j.engine.sourcesresolution;

import com.seed4j.api.error.GeneratorException;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;

class IncompatibleSourceException extends GeneratorException {

  public IncompatibleSourceException(MavenSource source, Seed4JApiVersion needed, Seed4JApiVersion host) {
    super(
      technical(SourcesResolutionErrorKey.INCOMPATIBLE_SOURCE)
        .message("Module source %s needs seed4j-api %s, the application provides seed4j-api %s".formatted(source, needed, host))
        .addParameter("source", source.toString())
        .addParameter("needed", needed.toString())
        .addParameter("provided", host.toString())
    );
  }
}
