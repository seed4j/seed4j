package com.seed4j.engine.sourcesresolution;

import com.seed4j.api.error.GeneratorException;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;

class MissingSeed4JApiException extends GeneratorException {

  public MissingSeed4JApiException(MavenSource source) {
    super(
      technical(SourcesResolutionErrorKey.MISSING_SEED4J_API)
        .message("Module source %s does not depend on seed4j-api".formatted(source))
        .addParameter("source", source.toString())
    );
  }
}
