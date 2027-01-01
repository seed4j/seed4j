package com.seed4j.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.engine.sourcesresolution.TestRepository;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@UnitTest
class Seed4JSourceExceptionTest {

  @TempDir
  private Path folder;

  @Test
  void shouldReportAnInvalidCoordinateAsASourceFailure() {
    assertThatThrownBy(() -> Seed4JDeclaredSource.coordinate("not-a-coordinate")).isInstanceOf(Seed4JSourceException.class);
  }

  @Test
  void shouldReportAMissingPathAsASourceFailure() {
    Seed4JDeclaredSource missing = Seed4JDeclaredSource.path(folder.resolve("missing"), List.of());

    assertThatThrownBy(() -> Seed4JEngine.builder().sources(List.of(missing)).build()).isInstanceOf(Seed4JSourceException.class);
  }

  @Test
  void shouldReportAnUnresolvableCoordinateAsASourceFailure() {
    TestRepository repository = TestRepository.in(folder);

    assertThatThrownBy(() ->
      Seed4JEngine.builder()
        .sources(List.of(Seed4JDeclaredSource.coordinate("com.example:missing:1.0.0")))
        .sourcesResolution(repository.resolution())
        .build()
    ).isInstanceOf(Seed4JSourceException.class);
  }

  @ParameterizedTest
  @ValueSource(
    strings = {
      "com.seed4j.engine.InvalidCoordinateException",
      "com.seed4j.engine.source.DuplicatedSourceException",
      "com.seed4j.engine.source.EmptySourceException",
      "com.seed4j.engine.source.UnknownSourcePathException",
      "com.seed4j.engine.source.UnreadableSourceException",
      "com.seed4j.engine.sourcesresolution.DuplicatedCoordinateException",
      "com.seed4j.engine.sourcesresolution.EmptyAggregatorException",
      "com.seed4j.engine.sourcesresolution.IncompatibleSourceException",
      "com.seed4j.engine.sourcesresolution.InvalidSeed4JApiVersionException",
      "com.seed4j.engine.sourcesresolution.MissingSeed4JApiException",
      "com.seed4j.engine.sourcesresolution.UnresolvableSourceException",
      "com.seed4j.engine.catalog.DuplicatedSlugException",
      "com.seed4j.engine.catalog.InvalidModulesGraphException",
      "com.seed4j.engine.catalog.UnknownDependencyException",
    }
  )
  void shouldReportEverySourcesFailureAsASourceFailure(String exception) throws ClassNotFoundException {
    assertThat(Class.forName(exception)).isAssignableTo(Seed4JSourceException.class);
  }
}
