package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourceVersions;
import java.util.List;

public interface SourcesVersionsReader {
  /**
   * The published versions of the given sources, in the order of the sources.
   */
  List<Seed4JSourceVersions> versions(List<MavenSource> sources);
}
