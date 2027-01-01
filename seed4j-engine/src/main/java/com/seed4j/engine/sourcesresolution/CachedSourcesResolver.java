package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourcesResolution;
import com.seed4j.engine.shared.EngineJson;
import com.seed4j.engine.shared.ExcludeFromGeneratedCodeCoverage;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Keeps the last resolution in a file of the cache folder, so that a start with the same coordinates and options does
 * no Maven work.
 *
 * <p>
 * The cache holds one entry, for the whole list of coordinates: the sources are few and resolved together, so a change
 * of the list resolves them all again. A resolution with a snapshot coordinate expires after the snapshots refresh
 * delay of the options: the snapshot jar keeps its path in the local repository, only a newer one has to be looked for.
 * </p>
 */
final class CachedSourcesResolver implements SourcesResolver {

  private static final Logger log = LoggerFactory.getLogger(CachedSourcesResolver.class);

  private static final int FORMAT = 2;
  private static final String CACHE_FILE = "sources-resolution.json";
  private static final ObjectMapper JSON = EngineJson.mapper();

  private final Seed4JSourcesResolution options;
  private final Clock clock;
  private final Supplier<SourcesResolver> resolver;

  CachedSourcesResolver(Seed4JSourcesResolution options, Clock clock, Supplier<SourcesResolver> resolver) {
    this.options = options;
    this.clock = clock;
    this.resolver = resolver;
  }

  @Override
  public List<ResolvedSource> resolve(List<MavenSource> sources) {
    CacheKey key = CacheKey.of(options, sources);
    boolean expiring = sources.stream().anyMatch(source -> source.version().endsWith("-SNAPSHOT"));

    return cached(key, expiring).orElseGet(() -> {
      List<ResolvedSource> resolved = resolver.get().resolve(sources);
      write(new CacheContent(FORMAT, key, clock.instant(), resolved.stream().map(CachedSource::from).toList()));

      return resolved;
    });
  }

  private Optional<List<ResolvedSource>> cached(CacheKey key, boolean expiring) {
    return read()
      .filter(content -> content.format() == FORMAT && key.equals(content.key()))
      .filter(content -> !expiring || isFresh(content))
      .flatMap(CachedSourcesResolver::resolvedSources);
  }

  private boolean isFresh(CacheContent content) {
    return Optional.ofNullable(content.resolvedAt())
      .map(resolvedAt -> resolvedAt.plus(options.snapshotsRefresh()).isAfter(clock.instant()))
      .orElse(false);
  }

  private static Optional<List<ResolvedSource>> resolvedSources(CacheContent content) {
    return Optional.ofNullable(content.sources()).flatMap(sources -> {
      try {
        return Optional.of(sources)
          .filter(cached -> cached.stream().allMatch(CachedSource::filesExist))
          .map(cached -> cached.stream().map(CachedSource::toResolved).toList());
      } catch (RuntimeException e) {
        log.debug("Unusable module sources resolution cache: {}", e.getMessage());

        return Optional.empty();
      }
    });
  }

  private Optional<CacheContent> read() {
    Path file = cacheFile();
    if (Files.notExists(file)) {
      return Optional.empty();
    }

    try {
      return Optional.ofNullable(JSON.readValue(file.toFile(), CacheContent.class));
    } catch (JacksonException e) {
      log.debug("Unreadable module sources resolution cache {}: {}", file, e.getMessage());

      return Optional.empty();
    }
  }

  private void write(CacheContent content) {
    try {
      Files.createDirectories(options.cacheFolder());
      Path temporary = Files.createTempFile(options.cacheFolder(), "sources-resolution", ".tmp");
      try {
        JSON.writerWithDefaultPrettyPrinter().writeValue(temporary.toFile(), content);
        move(temporary, cacheFile());
      } finally {
        Files.deleteIfExists(temporary);
      }
    } catch (IOException | JacksonException e) {
      log.warn("Can't write the module sources resolution cache in {}: {}", options.cacheFolder(), e.getMessage());
    }
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "The fallback runs only on file systems without atomic move")
  private static void move(Path temporary, Path target) throws IOException {
    try {
      Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE);
    } catch (AtomicMoveNotSupportedException e) {
      Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
    }
  }

  private Path cacheFile() {
    return options.cacheFolder().resolve(CACHE_FILE);
  }

  /**
   * The content of the cache file: any field can be missing from a file written by hand.
   */
  private record CacheContent(int format, @Nullable CacheKey key, @Nullable Instant resolvedAt, @Nullable List<CachedSource> sources) {}

  private record CacheKey(String settings, String localRepository, boolean offline, List<String> coordinates) {
    private static CacheKey of(Seed4JSourcesResolution options, List<MavenSource> sources) {
      return new CacheKey(
        absolute(options.settings()),
        Optional.ofNullable(options.localRepository()).map(CachedSourcesResolver::absolute).orElse(""),
        options.offline(),
        sources.stream().map(MavenSource::toString).toList()
      );
    }
  }

  private record CachedSource(String declared, String coordinate, String jar, List<String> dependencies, String apiVersion) {
    private static CachedSource from(ResolvedSource resolved) {
      return new CachedSource(
        resolved.declared().toString(),
        resolved.source().toString(),
        absolute(resolved.jar()),
        resolved.dependencies().stream().map(CachedSourcesResolver::absolute).toList(),
        resolved.apiVersion().toString()
      );
    }

    private boolean filesExist() {
      return Stream.concat(Stream.of(jar), dependencies.stream()).map(Path::of).allMatch(Files::exists);
    }

    private ResolvedSource toResolved() {
      return new ResolvedSource(
        Seed4JDeclaredSource.coordinate(declared),
        Seed4JDeclaredSource.coordinate(coordinate),
        Path.of(jar),
        dependencies.stream().map(Path::of).toList(),
        Seed4JApiVersion.parse(apiVersion)
      );
    }
  }

  private static String absolute(Path path) {
    return path.toAbsolutePath().normalize().toString();
  }
}
