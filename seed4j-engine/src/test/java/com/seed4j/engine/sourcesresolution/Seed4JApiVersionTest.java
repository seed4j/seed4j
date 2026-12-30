package com.seed4j.engine.sourcesresolution;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.api.error.GeneratorException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@UnitTest
class Seed4JApiVersionTest {

  @Test
  void shouldParseVersions() {
    assertThat(Seed4JApiVersion.parse("3.1.4")).isEqualTo(new Seed4JApiVersion(3, 1));
    assertThat(Seed4JApiVersion.parse("3.0.0-SNAPSHOT")).isEqualTo(new Seed4JApiVersion(3, 0));
    assertThat(Seed4JApiVersion.parse("3.2")).isEqualTo(new Seed4JApiVersion(3, 2));
  }

  @ParameterizedTest
  @ValueSource(strings = { "[3.0,4.0)", "3", "latest", " ", "3.x.0" })
  void shouldNotParseInvalidVersions(String version) {
    assertThatThrownBy(() -> Seed4JApiVersion.parse(version))
      .isExactlyInstanceOf(InvalidSeed4JApiVersionException.class)
      .hasMessageContaining(version);
  }

  @Test
  void shouldAcceptSameMajorWithLowerOrEqualMinor() {
    Seed4JApiVersion host = new Seed4JApiVersion(3, 2);

    assertThat(host.accepts(new Seed4JApiVersion(3, 0))).isTrue();
    assertThat(host.accepts(new Seed4JApiVersion(3, 2))).isTrue();
    assertThat(host.accepts(new Seed4JApiVersion(3, 3))).isFalse();
    assertThat(host.accepts(new Seed4JApiVersion(2, 9))).isFalse();
    assertThat(host.accepts(new Seed4JApiVersion(4, 0))).isFalse();
  }

  @Test
  void shouldReadHostVersion() {
    assertThat(Seed4JApiVersion.host()).isEqualTo(Seed4JApiVersion.parse(System.getProperty("seed4j-api.version")));
  }

  @Test
  void shouldNameMissingVersionFile() {
    assertThatThrownBy(() -> Seed4JApiVersion.read(Seed4JApiVersionTest.class, "/META-INF/missing-seed4j-api.properties"))
      .isInstanceOf(GeneratorException.class)
      .hasMessageContaining("/META-INF/missing-seed4j-api.properties");
  }

  @Test
  void shouldShowMajorAndMinor() {
    assertThat(new Seed4JApiVersion(3, 1)).hasToString("3.1");
  }
}
