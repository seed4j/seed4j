package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourceException;

class MissingSeed4JApiException extends Seed4JSourceException {

  public MissingSeed4JApiException(MavenSource source) {
    super(
      technical(SourcesResolutionErrorKey.MISSING_SEED4J_API)
        .message("Module source %s does not depend on seed4j-api".formatted(source))
        .addParameter("source", source.toString())
    );
  }
}
