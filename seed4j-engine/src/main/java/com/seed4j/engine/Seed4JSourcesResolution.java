package com.seed4j.engine;

import com.seed4j.api.error.Assert;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Where and how the engine resolves the module sources declared by Maven coordinate.
 *
 * @param settings
 *          the Maven settings file giving the repositories, mirrors, proxies and credentials
 * @param localRepository
 *          the Maven local repository holding the downloaded jars
 * @param offline
 *          true to use only the local repository
 * @param cacheFolder
 *          the folder of the resolution cache, letting a start with the same coordinates skip the resolution
 * @param snapshotsRefresh
 *          how long a resolution with a snapshot coordinate is kept before checking for a newer snapshot
 */
public record Seed4JSourcesResolution(Path settings, Path localRepository, boolean offline, Path cacheFolder, Duration snapshotsRefresh) {
  public Seed4JSourcesResolution {
    Assert.notNull("settings", settings);
    Assert.notNull("localRepository", localRepository);
    Assert.notNull("cacheFolder", cacheFolder);
    Assert.notNull("snapshotsRefresh", snapshotsRefresh);
  }

  /**
   * The Maven settings and local repository of the user ({@code ~/.m2}), online, cache in {@code ~/.cache/seed4j},
   * snapshots checked once a day, as Maven does by default.
   */
  public static Seed4JSourcesResolution defaults() {
    Path home = Path.of(System.getProperty("user.home"));

    return new Seed4JSourcesResolution(
      home.resolve(".m2").resolve("settings.xml"),
      home.resolve(".m2").resolve("repository"),
      false,
      home.resolve(".cache").resolve("seed4j"),
      Duration.ofDays(1)
    );
  }

  public Seed4JSourcesResolution settings(Path settings) {
    return new Seed4JSourcesResolution(settings, localRepository, offline, cacheFolder, snapshotsRefresh);
  }

  public Seed4JSourcesResolution localRepository(Path localRepository) {
    return new Seed4JSourcesResolution(settings, localRepository, offline, cacheFolder, snapshotsRefresh);
  }

  public Seed4JSourcesResolution offline(boolean offline) {
    return new Seed4JSourcesResolution(settings, localRepository, offline, cacheFolder, snapshotsRefresh);
  }

  public Seed4JSourcesResolution cacheFolder(Path cacheFolder) {
    return new Seed4JSourcesResolution(settings, localRepository, offline, cacheFolder, snapshotsRefresh);
  }

  public Seed4JSourcesResolution snapshotsRefresh(Duration snapshotsRefresh) {
    return new Seed4JSourcesResolution(settings, localRepository, offline, cacheFolder, snapshotsRefresh);
  }
}
