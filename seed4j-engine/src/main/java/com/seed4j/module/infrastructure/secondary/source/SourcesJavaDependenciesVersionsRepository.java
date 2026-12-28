package com.seed4j.module.infrastructure.secondary.source;

import com.seed4j.api.error.Assert;
import com.seed4j.api.javadependency.JavaDependenciesVersions;
import com.seed4j.module.domain.javadependency.JavaDependenciesVersionsRepository;
import com.seed4j.module.domain.source.Seed4JModuleSourceId;

public class SourcesJavaDependenciesVersionsRepository implements JavaDependenciesVersionsRepository {

  private final Seed4JSourcesVersions versions;

  public SourcesJavaDependenciesVersionsRepository(Seed4JSourcesVersions versions) {
    Assert.notNull("versions", versions);

    this.versions = versions;
  }

  @Override
  public JavaDependenciesVersions get(Seed4JModuleSourceId source) {
    return versions.java(source);
  }
}
