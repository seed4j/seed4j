package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JSourcesResolution;
import java.time.Clock;

/**
 * The resolver of the sources declared by coordinate: the cached resolution, done with MIMA only when the cache can't
 * be used, and the compatibility check of each source with the seed4j-api of the application.
 */
public final class SourcesResolvers {

  private SourcesResolvers() {}

  public static SourcesResolver resolver(Seed4JSourcesResolution options) {
    return new CompatibleSourcesResolver(
      Seed4JApiVersion.host(),
      new CachedSourcesResolver(options, Clock.systemUTC(), () -> new MimaSourcesResolver(options))
    );
  }

  public static SourcesVersionsReader versionsReader(Seed4JSourcesResolution options) {
    return new MimaSourcesVersionsReader(options, Seed4JApiVersion.host());
  }
}
