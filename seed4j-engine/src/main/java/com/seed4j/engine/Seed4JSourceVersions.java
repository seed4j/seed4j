package com.seed4j.engine;

import com.seed4j.api.error.Assert;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.sourcesresolution.SourcesResolvers;
import java.util.List;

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

  /**
   * The published versions of the given sources declared by coordinate, in their declaration order: up to date or not
   * ({@link #outdated()}), nothing for the local sources. Reads the repositories of the given resolution at each call,
   * without loading the sources (no engine needed). Changes nothing: updating the sources is up to the caller.
   */
  public static List<Seed4JSourceVersions> read(List<Seed4JDeclaredSource> sources, Seed4JSourcesResolution resolution) {
    Assert.notNull("sources", sources);
    Assert.notNull("resolution", resolution);

    List<MavenSource> coordinates = sources.stream().filter(MavenSource.class::isInstance).map(MavenSource.class::cast).toList();
    if (coordinates.isEmpty()) {
      return List.of();
    }

    return SourcesResolvers.versionsReader(resolution).versions(coordinates);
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
   * A newer version is published that the application can't use (needing a more recent seed4j-api, or with an unreadable
   * pom): it is never proposed.
   */
  public boolean newerIncompatible() {
    return !latest.equals(latestCompatible);
  }
}
