package com.seed4j.engine;

import static com.seed4j.engine.sourcesresolution.TestRepository.dependencies;
import static com.seed4j.engine.sourcesresolution.TestRepository.dependency;
import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import com.seed4j.engine.Seed4JDeclaredSource.LocalSource;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourceVersions.LocalSourceVersions;
import com.seed4j.engine.Seed4JSourceVersions.MavenSourceVersions;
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
    MavenSourceVersions versions = versions("1.2.0", "1.0.0");

    assertThat(versions.outdated()).isFalse();
    assertThat(versions.newerIncompatible()).isTrue();
  }

  @Test
  void shouldNotHaveNewerIncompatibleVersionWhenLatestIsCompatible() {
    assertThat(versions("1.1.0", "1.1.0").newerIncompatible()).isFalse();
  }

  @Test
  void shouldReadOneEntryPerDeclaredSourceInDeclarationOrder(@TempDir Path folder) {
    TestRepository repository = TestRepository.in(folder);
    String api = dependencies(dependency("com.seed4j:seed4j-api:" + HOST.major() + "." + HOST.minor() + ".0", "provided"));
    repository.publish("com.example:ext:1.0.0", api);
    repository.publish("com.example:ext:1.1.0", api);
    LocalSource local = Seed4JDeclaredSource.path(folder.resolve("missing.jar"), List.of());
    MavenSource coordinate = Seed4JDeclaredSource.coordinate("com.example:ext:1.0.0");

    List<Seed4JSourceVersions> versions = Seed4JSourceVersions.read(
      List.of(local, coordinate, coordinate),
      repository.resolutionWithRemote()
    );

    assertThat(versions).extracting(Seed4JSourceVersions::source).containsExactly(local, coordinate, coordinate);
    assertThat(versions.getFirst()).isEqualTo(new LocalSourceVersions(local));
    assertThat(versions.get(1)).isEqualTo(new MavenSourceVersions(coordinate, "1.1.0", "1.1.0"));
    assertThat(versions.get(2)).isEqualTo(versions.get(1));
  }

  @Test
  void shouldReadLocalSourcesWithoutRepository(@TempDir Path folder) {
    LocalSource local = Seed4JDeclaredSource.path(folder.resolve("local.jar"), List.of());

    assertThat(Seed4JSourceVersions.read(List.of(local), TestRepository.in(folder).resolution())).containsExactly(
      new LocalSourceVersions(local)
    );
  }

  private static MavenSourceVersions versions(String latest, String latestCompatible) {
    return new MavenSourceVersions(Seed4JDeclaredSource.coordinate("com.example:ext:1.0.0"), latest, latestCompatible);
  }
}
