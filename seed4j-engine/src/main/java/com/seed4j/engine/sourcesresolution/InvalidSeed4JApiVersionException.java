package com.seed4j.engine.sourcesresolution;

import com.seed4j.api.error.Seed4JException;

class InvalidSeed4JApiVersionException extends Seed4JException {

  public InvalidSeed4JApiVersionException(String version) {
    super(
      technical(SourcesResolutionErrorKey.INVALID_SEED4J_API_VERSION)
        .message("Can't read seed4j-api version \"%s\", expected major.minor[.patch][-qualifier]".formatted(version))
        .addParameter("version", version)
    );
  }
}
