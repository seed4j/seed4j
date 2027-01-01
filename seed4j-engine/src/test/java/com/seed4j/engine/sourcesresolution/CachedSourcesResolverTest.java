package com.seed4j.engine.sourcesresolution;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import com.seed4j.engine.Seed4JDeclaredSource;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourcesResolution;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@UnitTest
class CachedSourcesResolverTest {

  private static final MavenSource EXT = Seed4JDeclaredSource.coordinate("com.example:ext:1.0.0");
  private static final Instant NOW = Instant.parse("2026-12-30T10:00:00Z");
  private static final MavenSource OTHER = Seed4JDeclaredSource.coordinate("com.example:other:2.0.0");
  private static final MavenSource ALL = Seed4JDeclaredSource.coordinate("com.example:all:1.0.0");

  @TempDir
  private Path folder;

  private final CountingResolver resolver = new CountingResolver();

  @Test
  void shouldResolveOnFirstUse() {
    List<ResolvedSource> resolved = cached(options()).resolve(List.of(EXT));

    assertThat(resolver.calls).isEqualTo(1);
    assertThat(resolved).containsExactlyElementsOf(resolver.resolved(List.of(EXT)));
    assertThat(cacheFile()).exists();
  }

  @Test
  void shouldReadCacheOnSecondUse() {
    List<ResolvedSource> first = cached(options()).resolve(List.of(EXT, OTHER));

    List<ResolvedSource> second = cached(options()).resolve(List.of(EXT, OTHER));

    assertThat(resolver.calls).isEqualTo(1);
    assertThat(second).isEqualTo(first);
  }

  @Test
  void shouldResolveAgainWhenCoordinatesChange() {
    cached(options()).resolve(List.of(EXT, OTHER));

    cached(options()).resolve(List.of(OTHER, EXT));
    cached(options()).resolve(List.of(EXT));

    assertThat(resolver.calls).isEqualTo(3);
  }

  @Test
  void shouldResolveAgainWhenOptionsChange() {
    cached(options()).resolve(List.of(EXT));

    cached(options().offline(true)).resolve(List.of(EXT));

    assertThat(resolver.calls).isEqualTo(2);
  }

  @Test
  void shouldResolveAgainWhenCachedFileIsMissing() throws IOException {
    List<ResolvedSource> first = cached(options()).resolve(List.of(EXT));
    Files.delete(first.getFirst().dependencies().getFirst());

    cached(options()).resolve(List.of(EXT));

    assertThat(resolver.calls).isEqualTo(2);
  }

  @Test
  void shouldCacheSnapshotsUntilRefresh() {
    List<MavenSource> sources = List.of(EXT, Seed4JDeclaredSource.coordinate("com.example:core:1.1.0-SNAPSHOT"));

    cached(options(), NOW).resolve(sources);
    cached(options(), NOW.plus(Duration.ofHours(23))).resolve(sources);
    assertThat(resolver.calls).isEqualTo(1);

    cached(options(), NOW.plus(Duration.ofHours(25))).resolve(sources);
    assertThat(resolver.calls).isEqualTo(2);
  }

  @Test
  void shouldRefreshSnapshotsWithGivenDelay() {
    List<MavenSource> sources = List.of(Seed4JDeclaredSource.coordinate("com.example:core:1.1.0-SNAPSHOT"));
    Seed4JSourcesResolution hourly = options().snapshotsRefresh(Duration.ofHours(1));

    cached(hourly, NOW).resolve(sources);
    cached(hourly, NOW.plus(Duration.ofMinutes(61))).resolve(sources);

    assertThat(resolver.calls).isEqualTo(2);
  }

  @Test
  void shouldNotExpireReleases() {
    cached(options(), NOW).resolve(List.of(EXT));

    cached(options(), NOW.plus(Duration.ofDays(400))).resolve(List.of(EXT));

    assertThat(resolver.calls).isEqualTo(1);
  }

  @Test
  void shouldResolveAgainWhenCacheIsInvalidJson() throws IOException {
    Files.createDirectories(cacheFile().getParent());
    Files.writeString(cacheFile(), "{ not json", UTF_8);

    List<ResolvedSource> resolved = cached(options()).resolve(List.of(EXT));
    cached(options()).resolve(List.of(EXT));

    assertThat(resolver.calls).isEqualTo(1);
    assertThat(resolved).hasSize(1);
  }

  @Test
  void shouldKeepTheAggregatorOfCachedSources() {
    List<ResolvedSource> first = cached(options()).resolve(List.of(ALL, OTHER));

    List<ResolvedSource> second = cached(options()).resolve(List.of(ALL, OTHER));

    assertThat(resolver.calls).isEqualTo(1);
    assertThat(second).isEqualTo(first);
    assertThat(second).extracting(ResolvedSource::declared).containsExactly(ALL, ALL, OTHER);
  }

  @ParameterizedTest
  @ValueSource(ints = { 1, 99 })
  void shouldResolveAgainWhenCacheHasAnotherFormat(int format) throws IOException {
    cached(options()).resolve(List.of(EXT));
    Files.writeString(cacheFile(), Files.readString(cacheFile()).replace("\"format\" : 2", "\"format\" : " + format), UTF_8);

    cached(options()).resolve(List.of(EXT));
    cached(options()).resolve(List.of(EXT));

    assertThat(resolver.calls).isEqualTo(2);
  }

  @ParameterizedTest
  @ValueSource(strings = { "null", "{ \"format\" : 1 }", "{ \"format\" : 1, \"key\" : null, \"resolvedAt\" : null, \"sources\" : null }" })
  void shouldResolveAgainWhenCacheContentIsIncomplete(String content) throws IOException {
    Files.createDirectories(cacheFile().getParent());
    Files.writeString(cacheFile(), content, UTF_8);

    List<ResolvedSource> resolved = cached(options()).resolve(List.of(EXT));

    assertThat(resolver.calls).isEqualTo(1);
    assertThat(resolved).hasSize(1);
  }

  @ParameterizedTest
  @ValueSource(strings = { "\"coordinate\" : \"com.example:ext:1.0.0\"|\"coordinate\" : \"not a coordinate\"", "\"3.1\"|\"latest\"" })
  void shouldResolveAgainWhenCachedSourceIsInvalid(String replacement) throws IOException {
    cached(options()).resolve(List.of(EXT));
    String[] parts = replacement.split("\\|");
    Files.writeString(cacheFile(), Files.readString(cacheFile()).replace(parts[0], parts[1]), UTF_8);

    cached(options()).resolve(List.of(EXT));

    assertThat(resolver.calls).isEqualTo(2);
  }

  @Test
  void shouldNotLeaveTemporaryFileWhenCacheCannotBeMoved() throws IOException {
    Files.createDirectories(cacheFile().resolve("not-empty"));

    List<ResolvedSource> resolved = cached(options()).resolve(List.of(EXT));

    assertThat(resolved).hasSize(1);
    try (Stream<Path> files = Files.list(cacheFile().getParent())) {
      assertThat(files)
        .extracting(file -> file.getFileName().toString())
        .containsExactly("sources-resolution.json");
    }
  }

  @Test
  void shouldCreateCacheFolder() {
    Seed4JSourcesResolution options = options().cacheFolder(folder.resolve("deep").resolve("cache"));

    cached(options).resolve(List.of(EXT));

    assertThat(folder.resolve("deep").resolve("cache").resolve("sources-resolution.json")).exists();
  }

  @Test
  void shouldResolveWhenCacheCannotBeWritten() throws IOException {
    Path notAFolder = Files.writeString(folder.resolve("not-a-folder"), "file", UTF_8);

    List<ResolvedSource> resolved = cached(options().cacheFolder(notAFolder)).resolve(List.of(EXT));

    assertThat(resolved).hasSize(1);
  }

  private CachedSourcesResolver cached(Seed4JSourcesResolution options) {
    return cached(options, NOW);
  }

  private CachedSourcesResolver cached(Seed4JSourcesResolution options, Instant now) {
    return new CachedSourcesResolver(options, Clock.fixed(now, ZoneOffset.UTC), () -> resolver);
  }

  private Seed4JSourcesResolution options() {
    return Seed4JSourcesResolution.defaults()
      .settings(folder.resolve("settings.xml"))
      .localRepository(folder.resolve("repository"))
      .cacheFolder(folder.resolve("cache"));
  }

  private Path cacheFile() {
    return folder.resolve("cache").resolve("sources-resolution.json");
  }

  private final class CountingResolver implements SourcesResolver {

    private int calls;

    @Override
    public List<ResolvedSource> resolve(List<MavenSource> sources) {
      calls++;

      return resolved(sources);
    }

    private List<ResolvedSource> resolved(List<MavenSource> sources) {
      List<ResolvedSource> resolved = new ArrayList<>();
      for (MavenSource source : sources) {
        if (source.equals(ALL)) {
          resolved.add(resolved(ALL, EXT));
          resolved.add(resolved(ALL, Seed4JDeclaredSource.coordinate("com.example:third:1.0.0")));
        } else {
          resolved.add(resolved(source, source));
        }
      }

      return resolved;
    }

    private ResolvedSource resolved(MavenSource declared, MavenSource source) {
      return new ResolvedSource(
        declared,
        source,
        file(source.artifactId() + ".jar"),
        List.of(file(source.artifactId() + "-lib.jar")),
        new Seed4JApiVersion(3, 1)
      );
    }

    private Path file(String name) {
      Path file = folder.resolve("jars").resolve(name);

      try {
        Files.createDirectories(file.getParent());
        if (Files.notExists(file)) {
          Files.writeString(file, name, UTF_8);
        }
      } catch (IOException e) {
        throw new UncheckedIOException(e);
      }

      return file;
    }
  }
}
