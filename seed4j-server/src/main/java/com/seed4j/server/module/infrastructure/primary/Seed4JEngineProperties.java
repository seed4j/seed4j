package com.seed4j.server.module.infrastructure.primary;

import com.seed4j.engine.Seed4JDeclaredSource;
import com.seed4j.engine.Seed4JSourcesResolution;
import com.seed4j.engine.catalog.Seed4JHiddenModules;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.stream.IntStream;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("seed4j")
record Seed4JEngineProperties(
  @DefaultValue HiddenResources hiddenResources,
  @DefaultValue("presets") String presetFolder,
  @DefaultValue List<SourceProperties> sources,
  boolean sourcesFromClasspath,
  @DefaultValue SourcesResolutionProperties sourcesResolution
) {
  Seed4JHiddenModules hiddenModules() {
    return new Seed4JHiddenModules(hiddenResources.slugs(), hiddenResources.tags());
  }

  List<Seed4JDeclaredSource> declaredSources() {
    return IntStream.range(0, sources.size())
      .mapToObj(index -> sources.get(index).declared(index))
      .toList();
  }

  Seed4JSourcesResolution resolution() {
    return sourcesResolution.resolution();
  }

  /**
   * The modules of the application classpath instead of the declared sources: configured (tests, development run) or
   * in a native image, which can't load classes at runtime.
   */
  boolean useSourcesFromClasspath(boolean inNativeImage) {
    return sourcesFromClasspath || inNativeImage;
  }

  record HiddenResources(@DefaultValue List<String> slugs, @DefaultValue List<String> tags) {}

  record SourceProperties(@Nullable String coordinate, @Nullable String path, @DefaultValue List<String> dependencies) {
    private Seed4JDeclaredSource declared(int index) {
      if (coordinate != null && path == null) {
        return Seed4JDeclaredSource.coordinate(coordinate);
      }

      if (path != null && coordinate == null) {
        return Seed4JDeclaredSource.path(absolute(path), dependencies.stream().map(SourceProperties::absolute).toList());
      }

      throw new InvalidSourcePropertiesException(index);
    }

    private static Path absolute(String path) {
      return Path.of(path).toAbsolutePath();
    }
  }

  record SourcesResolutionProperties(
    @Nullable String settings,
    @Nullable String localRepository,
    boolean offline,
    @Nullable String cacheFolder,
    @Nullable Duration snapshotsRefresh
  ) {
    private Seed4JSourcesResolution resolution() {
      Seed4JSourcesResolution resolution = Seed4JSourcesResolution.defaults().offline(offline);

      if (settings != null) {
        resolution = resolution.settings(Path.of(settings));
      }

      if (localRepository != null) {
        resolution = resolution.localRepository(Path.of(localRepository));
      }

      if (cacheFolder != null) {
        resolution = resolution.cacheFolder(Path.of(cacheFolder));
      }

      if (snapshotsRefresh != null) {
        resolution = resolution.snapshotsRefresh(snapshotsRefresh);
      }

      return resolution;
    }
  }
}
