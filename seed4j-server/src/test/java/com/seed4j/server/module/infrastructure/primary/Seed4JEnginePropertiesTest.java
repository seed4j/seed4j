package com.seed4j.server.module.infrastructure.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.engine.Seed4JDeclaredSource;
import com.seed4j.engine.Seed4JSourcesResolution;
import com.seed4j.server.UnitTest;
import com.seed4j.server.module.infrastructure.primary.Seed4JEngineProperties.HiddenResources;
import com.seed4j.server.module.infrastructure.primary.Seed4JEngineProperties.SourceProperties;
import com.seed4j.server.module.infrastructure.primary.Seed4JEngineProperties.SourcesResolutionProperties;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JEnginePropertiesTest {

  private static final SourcesResolutionProperties DEFAULT_RESOLUTION = new SourcesResolutionProperties(null, null, false, null, null);

  @Test
  void shouldDeclareCoordinateSource() {
    Seed4JEngineProperties properties = properties(List.of(coordinate("com.example:ext:1.0.0")));

    assertThat(properties.declaredSources()).containsExactly(Seed4JDeclaredSource.coordinate("com.example:ext:1.0.0"));
  }

  @Test
  void shouldDeclarePathSourceWithDependencies() {
    Path extension = Path.of("ext.jar").toAbsolutePath();
    Path library = Path.of("lib.jar").toAbsolutePath();
    Seed4JEngineProperties properties = properties(List.of(new SourceProperties(null, extension.toString(), List.of(library.toString()))));

    assertThat(properties.declaredSources()).containsExactly(Seed4JDeclaredSource.path(extension, List.of(library)));
  }

  @Test
  void shouldResolveRelativePathsAgainstWorkingDirectory() {
    Seed4JEngineProperties properties = properties(List.of(new SourceProperties(null, "ext.jar", List.of("lib.jar"))));

    assertThat(properties.declaredSources()).containsExactly(
      Seed4JDeclaredSource.path(Path.of("ext.jar").toAbsolutePath(), List.of(Path.of("lib.jar").toAbsolutePath()))
    );
  }

  @Test
  void shouldKeepSourcesOrder() {
    Seed4JEngineProperties properties = properties(
      List.of(new SourceProperties(null, "ext.jar", List.of()), coordinate("com.example:ext:1.0.0"))
    );

    assertThat(properties.declaredSources()).containsExactly(
      Seed4JDeclaredSource.path(Path.of("ext.jar").toAbsolutePath(), List.of()),
      Seed4JDeclaredSource.coordinate("com.example:ext:1.0.0")
    );
  }

  @Test
  void shouldRejectSourceWithCoordinateAndPath() {
    Seed4JEngineProperties properties = properties(
      List.of(coordinate("com.example:ext:1.0.0"), new SourceProperties("com.example:other:1.0.0", "other.jar", List.of()))
    );

    assertThatThrownBy(properties::declaredSources)
      .isExactlyInstanceOf(InvalidSourcePropertiesException.class)
      .hasMessageContaining("seed4j.sources[1]");
  }

  @Test
  void shouldRejectEmptySource() {
    Seed4JEngineProperties properties = properties(
      List.of(coordinate("com.example:ext:1.0.0"), new SourceProperties(null, null, List.of()))
    );

    assertThatThrownBy(properties::declaredSources)
      .isExactlyInstanceOf(InvalidSourcePropertiesException.class)
      .hasMessageContaining("seed4j.sources[1]");
  }

  @Test
  void shouldUseDefaultResolution() {
    assertThat(properties(List.of()).resolution()).isEqualTo(Seed4JSourcesResolution.defaults());
  }

  @Test
  void shouldOverrideResolution() {
    Seed4JEngineProperties properties = new Seed4JEngineProperties(
      new HiddenResources(List.of(), List.of()),
      "presets",
      List.of(),
      false,
      new SourcesResolutionProperties("settings.xml", "repository", true, "cache", Duration.ofHours(2))
    );

    assertThat(properties.resolution()).isEqualTo(
      new Seed4JSourcesResolution(Path.of("settings.xml"), Path.of("repository"), true, Path.of("cache"), Duration.ofHours(2))
    );
  }

  @Test
  void shouldUseSourcesFromClasspathWhenConfiguredOrNative() {
    assertThat(properties(false).useSourcesFromClasspath(false)).isFalse();
    assertThat(properties(true).useSourcesFromClasspath(false)).isTrue();
    assertThat(properties(false).useSourcesFromClasspath(true)).isTrue();
  }

  private static Seed4JEngineProperties properties(List<SourceProperties> sources) {
    return new Seed4JEngineProperties(new HiddenResources(List.of(), List.of()), "presets", sources, false, DEFAULT_RESOLUTION);
  }

  private static Seed4JEngineProperties properties(boolean sourcesFromClasspath) {
    return new Seed4JEngineProperties(
      new HiddenResources(List.of(), List.of()),
      "presets",
      List.of(),
      sourcesFromClasspath,
      DEFAULT_RESOLUTION
    );
  }

  private static SourceProperties coordinate(String coordinate) {
    return new SourceProperties(coordinate, null, List.of());
  }
}
