package com.seed4j.module.infrastructure.secondary;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import com.seed4j.module.domain.resource.Seed4JDependenciesVersions;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class TestDependenciesVersionsTest {

  @Test
  void shouldDeclareExistingFrozenFiles() {
    Seed4JDependenciesVersions versions = new TestDependenciesVersions().get();
    List<String> paths = new ArrayList<>();
    versions.maven().ifPresent(paths::add);
    versions.gradleVersionCatalog().ifPresent(paths::add);
    versions.docker().ifPresent(paths::add);
    paths.addAll(versions.npm().values());

    assertThat(paths)
      .hasSize(8)
      .allSatisfy(path -> assertThat(getClass().getResource(path)).as(path).isNotNull());
  }
}
