package com.seed4j.engine;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JSourcesResolutionTest {

  @Test
  void shouldUseMavenFilesOfUserByDefault() {
    Path home = Path.of(System.getProperty("user.home"));

    Seed4JSourcesResolution resolution = Seed4JSourcesResolution.defaults();

    assertThat(resolution.settings()).isEqualTo(home.resolve(".m2/settings.xml"));
    assertThat(resolution.localRepository()).isEqualTo(home.resolve(".m2/repository"));
    assertThat(resolution.offline()).isFalse();
    assertThat(resolution.cacheFolder()).isEqualTo(home.resolve(".cache/seed4j"));
    assertThat(resolution.snapshotsRefresh()).isEqualTo(Duration.ofDays(1));
  }

  @Test
  void shouldChangeEachOption() {
    Seed4JSourcesResolution resolution = Seed4JSourcesResolution.defaults()
      .settings(Path.of("settings.xml"))
      .localRepository(Path.of("repository"))
      .offline(true)
      .cacheFolder(Path.of("cache"))
      .snapshotsRefresh(Duration.ofHours(2));

    assertThat(resolution).isEqualTo(
      new Seed4JSourcesResolution(Path.of("settings.xml"), Path.of("repository"), true, Path.of("cache"), Duration.ofHours(2))
    );
  }
}
