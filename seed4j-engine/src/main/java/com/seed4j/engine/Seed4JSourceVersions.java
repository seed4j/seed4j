package com.seed4j.engine;

import com.seed4j.api.error.Assert;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;

/**
 * The versions of a module source declared by coordinate: the latest published version and the latest one compatible with
 * the seed4j-api of the application, both the declared version when nothing newer is published.
 */
public record Seed4JSourceVersions(MavenSource source, String latest, String latestCompatible) {
  public Seed4JSourceVersions {
    Assert.notNull("source", source);
    Assert.notBlank("latest", latest);
    Assert.notBlank("latestCompatible", latestCompatible);
  }

  public String declared() {
    return source.version();
  }

  /**
   * A newer version compatible with the application is published: the source can be updated to {@link #latestCompatible()}.
   */
  public boolean outdated() {
    return !latestCompatible.equals(declared());
  }

  /**
   * A newer version needs a more recent seed4j-api than the one of the application: it is never proposed.
   */
  public boolean newerIncompatible() {
    return !latest.equals(latestCompatible);
  }
}
