package com.seed4j.engine;

import com.seed4j.api.error.Assert;
import com.seed4j.engine.Seed4JDeclaredSource.LocalSource;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.sourcesresolution.SourcesResolvers;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The versions of a declared module source: the published versions of a source declared by coordinate
 * ({@link MavenSourceVersions}), none for a source declared by path ({@link LocalSourceVersions}).
 */
public sealed interface Seed4JSourceVersions {
  /**
   * The versions of each given source, in their declaration order: one entry per source, duplicates included. Reads the
   * repositories of the given resolution at each call, only for the sources declared by coordinate, without loading the
   * sources (no engine needed). Changes nothing: updating the sources is up to the caller.
   */
  static List<Seed4JSourceVersions> read(List<Seed4JDeclaredSource> sources, Seed4JSourcesResolution resolution) {
    Assert.notNull("sources", sources);
    Assert.notNull("resolution", resolution);

    List<MavenSource> coordinates = sources.stream().filter(MavenSource.class::isInstance).map(MavenSource.class::cast).toList();
    Iterator<MavenSourceVersions> published = coordinates.isEmpty()
      ? List.<MavenSourceVersions>of().iterator()
      : SourcesResolvers.versionsReader(resolution).versions(coordinates).iterator();

    List<Seed4JSourceVersions> versions = new ArrayList<>();
    for (Seed4JDeclaredSource source : sources) {
      versions.add(
        switch (source) {
          case MavenSource _ -> published.next();
          case LocalSource local -> new LocalSourceVersions(local);
        }
      );
    }

    return List.copyOf(versions);
  }

  Seed4JDeclaredSource source();

  /**
   * The versions of a source declared by coordinate: the latest published version and the latest one compatible with the
   * seed4j-api of the application, both the declared version when nothing newer is published.
   */
  record MavenSourceVersions(MavenSource source, String latest, String latestCompatible) implements Seed4JSourceVersions {
    public MavenSourceVersions {
      Assert.notNull("source", source);
      Assert.notBlank("latest", latest);
      Assert.notBlank("latestCompatible", latestCompatible);
    }

    public String declared() {
      return source.version();
    }

    /**
     * A newer version compatible with the application is published: the source can be updated to
     * {@link #latestCompatible()}.
     */
    public boolean outdated() {
      return !latestCompatible.equals(declared());
    }

    /**
     * A newer version is published that the application can't use (needing a more recent seed4j-api, or with an
     * unreadable pom): it is never proposed.
     */
    public boolean newerIncompatible() {
      return !latest.equals(latestCompatible);
    }
  }

  /**
   * A source declared by path: it has no published versions, its content is whatever the path holds.
   */
  record LocalSourceVersions(LocalSource source) implements Seed4JSourceVersions {
    public LocalSourceVersions {
      Assert.notNull("source", source);
    }
  }
}
