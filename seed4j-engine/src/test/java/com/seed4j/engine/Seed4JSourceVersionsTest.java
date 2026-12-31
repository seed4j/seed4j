package com.seed4j.engine;

import static com.seed4j.engine.sourcesresolution.TestRepository.dependencies;
import static com.seed4j.engine.sourcesresolution.TestRepository.dependency;
import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import com.seed4j.engine.sourcesresolution.Seed4JApiVersion;
import com.seed4j.engine.sourcesresolution.TestRepository;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class Seed4JSourceVersionsTest {

  private static final Seed4JApiVersion HOST = Seed4JApiVersion.host();

  @Test
  void shouldGetDeclaredVersionFromSource() {
    assertThat(versions("1.0.0", "1.0.0").declared()).isEqualTo("1.0.0");
  }

  @Test
  void shouldBeOutdatedWithNewerCompatibleVersion() {
    assertThat(versions("1.2.0", "1.1.0").outdated()).isTrue();
  }

  @Test
  void shouldNotBeOutdatedWithoutNewerCompatibleVersion() {
    Seed4JSourceVersions versions = versions("1.2.0", "1.0.0");

    assertThat(versions.outdated()).isFalse();
    assertThat(versions.newerIncompatible()).isTrue();
  }

  @Test
  void shouldNotHaveNewerIncompatibleVersionWhenLatestIsCompatible() {
    assertThat(versions("1.1.0", "1.1.0").newerIncompatible()).isFalse();
  }

  @Test
  void shouldReadVersionsOfCoordinateSourcesWithoutLoadingThem(@TempDir Path folder) {
    TestRepository repository = TestRepository.in(folder);
    String api = dependencies(dependency("com.seed4j:seed4j-api:" + HOST.major() + "." + HOST.minor() + ".0", "provided"));
    repository.publish("com.example:ext:1.0.0", api);
    repository.publish("com.example:ext:1.1.0", api);
    Seed4JDeclaredSource local = Seed4JDeclaredSource.path(folder.resolve("missing.jar"), List.of());
    Seed4JDeclaredSource coordinate = Seed4JDeclaredSource.coordinate("com.example:ext:1.0.0");

    assertThat(Seed4JSourceVersions.read(List.of(local, coordinate), repository.resolutionWithRemote()))
      .singleElement()
      .satisfies(versions -> {
        assertThat(versions.source()).isEqualTo(coordinate);
        assertThat(versions.latestCompatible()).isEqualTo("1.1.0");
        assertThat(versions.outdated()).isTrue();
      });
  }

  @Test
  void shouldReadNoVersionsWithoutCoordinateSources(@TempDir Path folder) {
    Seed4JDeclaredSource local = Seed4JDeclaredSource.path(folder.resolve("local.jar"), List.of());

    assertThat(Seed4JSourceVersions.read(List.of(local), TestRepository.in(folder).resolution())).isEmpty();
  }

  private static Seed4JSourceVersions versions(String latest, String latestCompatible) {
    return new Seed4JSourceVersions(Seed4JDeclaredSource.coordinate("com.example:ext:1.0.0"), latest, latestCompatible);
  }
}
