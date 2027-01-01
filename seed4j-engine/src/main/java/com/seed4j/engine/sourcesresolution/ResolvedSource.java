package com.seed4j.engine.sourcesresolution;

import com.seed4j.api.error.Assert;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import java.nio.file.Path;
import java.util.List;

/**
 * A module source found in the Maven repositories.
 *
 * @param declared
 *          the declared coordinate it comes from: the source itself, or the aggregator grouping it
 * @param source
 *          the coordinate of the source
 * @param jar
 *          the jar of the source
 * @param dependencies
 *          the jars of its runtime dependencies, without seed4j-api
 * @param apiVersion
 *          the version of seed4j-api the source is built with
 */
public record ResolvedSource(MavenSource declared, MavenSource source, Path jar, List<Path> dependencies, Seed4JApiVersion apiVersion) {
  public ResolvedSource {
    Assert.notNull("declared", declared);
    Assert.notNull("source", source);
    Assert.notNull("jar", jar);
    Assert.notNull("dependencies", dependencies);
    Assert.notNull("apiVersion", apiVersion);

    dependencies = List.copyOf(dependencies);
  }
}
