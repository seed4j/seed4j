package com.seed4j.engine;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JDeclaredSourceTest {

  @Test
  void shouldGetPaths() {
    Seed4JDeclaredSource source = Seed4JDeclaredSource.path(Path.of("ext.jar"), List.of(Path.of("lib.jar")));

    assertThat(source.location()).isEqualTo(Path.of("ext.jar"));
    assertThat(source.dependencies()).containsExactly(Path.of("lib.jar"));
  }

  @Test
  void shouldNotChangeWithDependenciesChanges() {
    List<Path> dependencies = new ArrayList<>(List.of(Path.of("lib.jar")));
    Seed4JDeclaredSource source = Seed4JDeclaredSource.path(Path.of("ext.jar"), dependencies);

    dependencies.add(Path.of("other.jar"));

    assertThat(source.dependencies()).containsExactly(Path.of("lib.jar"));
  }
}
