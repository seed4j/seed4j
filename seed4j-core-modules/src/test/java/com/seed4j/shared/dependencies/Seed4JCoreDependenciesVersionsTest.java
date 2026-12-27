package com.seed4j.shared.dependencies;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import com.seed4j.module.domain.nodejs.Seed4JNodePackagesVersionSource;
import com.seed4j.module.domain.resource.Seed4JDependenciesVersions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JCoreDependenciesVersionsTest {

  private final Seed4JDependenciesVersions versions = new Seed4JCoreDependenciesVersions().get();

  @Test
  void shouldDeclareExistingFiles() {
    List<String> paths = new ArrayList<>();
    versions.maven().ifPresent(paths::add);
    versions.gradleVersionCatalog().ifPresent(paths::add);
    versions.docker().ifPresent(paths::add);
    paths.addAll(versions.npm().values());

    assertThat(paths)
      .hasSize(8)
      .allSatisfy(path -> assertThat(getClass().getResource(path)).as(path).isNotNull());
  }

  @Test
  void shouldDeclareEveryCoreNpmSource() {
    assertThat(versions.npm().keySet()).containsExactlyElementsOf(
      Arrays.stream(Seed4JNodePackagesVersionSource.values()).map(Seed4JNodePackagesVersionSource::build).toList()
    );
  }
}
