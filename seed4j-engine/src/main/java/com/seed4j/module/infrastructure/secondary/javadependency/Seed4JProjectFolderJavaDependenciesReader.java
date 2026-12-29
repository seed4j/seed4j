package com.seed4j.module.infrastructure.secondary.javadependency;

import com.seed4j.api.javadependency.ProjectJavaDependencies;
import com.seed4j.api.properties.Seed4JProjectFolder;

/**
 * <p>
 * Read java dependencies in existing Seed4J project folder.
 * </p>
 */
public interface Seed4JProjectFolderJavaDependenciesReader {
  ProjectJavaDependencies get(Seed4JProjectFolder folder);
}
