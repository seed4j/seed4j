package com.seed4j.module.domain.javadependency;

import com.seed4j.module.domain.source.Seed4JModuleSourceId;

public interface JavaDependenciesVersionsRepository {
  JavaDependenciesVersions get(Seed4JModuleSourceId source);
}
