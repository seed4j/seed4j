package com.seed4j.engine.javabuild;

import com.seed4j.api.javadependency.JavaDependenciesVersions;
import com.seed4j.engine.source.Seed4JModuleSourceId;

public interface JavaDependenciesVersionsRepository {
  JavaDependenciesVersions get(Seed4JModuleSourceId source);
}
