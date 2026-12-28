package com.seed4j;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class EngineResourcesPathsTest {

  @Test
  void shouldNotReferenceCoreModulesResources() throws IOException {
    try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
      List<Path> referencing = files
        .filter(file -> file.toString().endsWith(".java"))
        .filter(file -> contains(file, "/generator/dependencies"))
        .toList();

      assertThat(referencing).as("The engine reads the versions files declared by the module sources").isEmpty();
    }
  }

  private static boolean contains(Path file, String text) {
    try {
      return Files.readString(file).contains(text);
    } catch (IOException e) {
      throw new AssertionError(e);
    }
  }
}
