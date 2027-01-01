package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourceException;

class UnresolvableSourceException extends Seed4JSourceException {

  public UnresolvableSourceException(MavenSource source, boolean offline, String repositories, Throwable cause) {
    super(
      technical(SourcesResolutionErrorKey.UNRESOLVABLE_SOURCE)
        .message(
          "Can't resolve module source %s%s from %s: %s".formatted(source, offline ? " (offline)" : "", repositories, cause.getMessage())
        )
        .cause(cause)
        .addParameter("source", source.toString())
        .addParameter("repositories", repositories)
    );
  }
}
