package com.seed4j.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.engine.Seed4JDeclaredSource.LocalSource;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@UnitTest
class Seed4JDeclaredSourceTest {

  @Test
  void shouldGetPaths() {
    LocalSource source = Seed4JDeclaredSource.path(Path.of("ext.jar"), List.of(Path.of("lib.jar")));

    assertThat(source.location()).isEqualTo(Path.of("ext.jar"));
    assertThat(source.dependencies()).containsExactly(Path.of("lib.jar"));
  }

  @Test
  void shouldNotChangeWithDependenciesChanges() {
    List<Path> dependencies = new ArrayList<>(List.of(Path.of("lib.jar")));
    LocalSource source = Seed4JDeclaredSource.path(Path.of("ext.jar"), dependencies);

    dependencies.add(Path.of("other.jar"));

    assertThat(source.dependencies()).containsExactly(Path.of("lib.jar"));
  }

  @Test
  void shouldParseCoordinate() {
    MavenSource source = Seed4JDeclaredSource.coordinate("com.example:ext:1.2.0");

    assertThat(source).isEqualTo(new MavenSource("com.example", "ext", "1.2.0"));
    assertThat(source).hasToString("com.example:ext:1.2.0");
  }

  @ParameterizedTest
  @ValueSource(strings = { "com.example:ext", "com.example:ext:1.0:jar", "com.example::1.0", "a:b: ", "" })
  void shouldRejectInvalidCoordinates(String coordinate) {
    assertThatThrownBy(() -> Seed4JDeclaredSource.coordinate(coordinate))
      .isExactlyInstanceOf(InvalidCoordinateException.class)
      .hasMessageContaining("\"" + coordinate + "\"");
  }
}
