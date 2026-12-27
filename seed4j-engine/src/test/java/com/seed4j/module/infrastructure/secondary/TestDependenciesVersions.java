package com.seed4j.module.infrastructure.secondary;

import com.seed4j.module.domain.nodejs.NodePackagesVersionSource;
import com.seed4j.module.domain.resource.Seed4JDependenciesVersions;
import com.seed4j.module.domain.resource.Seed4JDependenciesVersionsProvider;
import java.util.List;

/**
 * Declares the frozen copies of the official dependencies versions files used by the engine tests.
 */
public class TestDependenciesVersions implements Seed4JDependenciesVersionsProvider {

  private static final String DEPENDENCIES = "/generator/dependencies/";
  private static final List<String> NPM_SOURCES = List.of("common", "angular", "react", "svelte", "vue");

  @Override
  public Seed4JDependenciesVersions get() {
    Seed4JDependenciesVersions.Builder builder = Seed4JDependenciesVersions.builder()
      .maven(DEPENDENCIES + "pom.xml")
      .gradleVersionCatalog(DEPENDENCIES + "gradle/libs.versions.toml")
      .docker(DEPENDENCIES + "Dockerfile");

    NPM_SOURCES.forEach(source -> builder.npm(new NodePackagesVersionSource(source), DEPENDENCIES + source + "/package.json"));

    return builder.build();
  }
}
