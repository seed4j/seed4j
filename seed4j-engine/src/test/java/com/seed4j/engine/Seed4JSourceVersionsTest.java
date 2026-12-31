package com.seed4j.engine;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JSourceVersionsTest {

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

  private static Seed4JSourceVersions versions(String latest, String latestCompatible) {
    return new Seed4JSourceVersions(Seed4JDeclaredSource.coordinate("com.example:ext:1.0.0"), latest, latestCompatible);
  }
}
