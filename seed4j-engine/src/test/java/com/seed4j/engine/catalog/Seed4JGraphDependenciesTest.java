package com.seed4j.engine.catalog;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.moduledependency.Seed4JLandscapeDependency;
import com.seed4j.api.moduledependency.Seed4JModuleDependency;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JGraphDependenciesTest {

  @Test
  void shouldGetEmptyDependenciesFromNullDependencies() {
    assertThat(Seed4JGraphDependencies.of(null)).isEmpty();
  }

  @Test
  void shouldGetEmptyDependenciesFromEmptyDependencies() {
    assertThat(Seed4JGraphDependencies.of(List.of())).isEmpty();
  }

  @Test
  void shouldGetDependenciesFromActualDependencies() {
    assertThat(Seed4JGraphDependencies.of(dependencies())).contains(new Seed4JGraphDependencies(dependencies()));
  }

  private List<Seed4JLandscapeDependency> dependencies() {
    return List.of(dependency());
  }

  private Seed4JModuleDependency dependency() {
    return new Seed4JModuleDependency(new Seed4JModuleSlug("slug"));
  }
}
