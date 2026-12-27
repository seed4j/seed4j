package com.seed4j.shared.dependencies;

import com.google.auto.service.AutoService;
import com.seed4j.module.domain.nodejs.Seed4JNodePackagesVersionSource;
import com.seed4j.module.domain.resource.Seed4JDependenciesVersions;
import com.seed4j.module.domain.resource.Seed4JDependenciesVersionsProvider;

@AutoService(Seed4JDependenciesVersionsProvider.class)
public class Seed4JCoreDependenciesVersions implements Seed4JDependenciesVersionsProvider {

  private static final String DEPENDENCIES = "/generator/dependencies/";

  @Override
  public Seed4JDependenciesVersions get() {
    Seed4JDependenciesVersions.Builder builder = Seed4JDependenciesVersions.builder()
      .maven(DEPENDENCIES + "pom.xml")
      .gradleVersionCatalog(DEPENDENCIES + "gradle/libs.versions.toml")
      .docker(DEPENDENCIES + "Dockerfile");

    for (Seed4JNodePackagesVersionSource source : Seed4JNodePackagesVersionSource.values()) {
      builder.npm(source, DEPENDENCIES + source.build().name() + "/package.json");
    }

    return builder.build();
  }
}
