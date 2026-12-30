package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import java.util.List;

/**
 * Finds the jars of module sources declared by Maven coordinate.
 */
public interface SourcesResolver {
  /**
   * The jars of the given sources and of their dependencies, in the order of the sources.
   */
  List<ResolvedSource> resolve(List<MavenSource> sources);
}
