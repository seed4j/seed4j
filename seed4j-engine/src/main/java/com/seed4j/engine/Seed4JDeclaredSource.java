package com.seed4j.engine;

import com.seed4j.api.error.Assert;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;

/**
 * A module source given to the engine: a jar, or a classes folder, with the jars and folders of its dependencies.
 *
 * @param location
 *          the jar or the classes folder of the source
 * @param dependencies
 *          the jars and folders of the dependencies of the source, without seed4j-api, which the engine provides
 */
public record Seed4JDeclaredSource(Path location, List<Path> dependencies) {
  public Seed4JDeclaredSource {
    Assert.notNull("location", location);
    Assert.notNull("dependencies", dependencies);

    dependencies = List.copyOf(dependencies);
  }

  /**
   * A source read from a local path.
   *
   * @param location
   *          the jar or the classes folder of the source
   * @param dependencies
   *          the jars and folders of the dependencies of the source, without seed4j-api, which the engine provides
   * @return The declared source
   */
  public static Seed4JDeclaredSource path(Path location, Collection<Path> dependencies) {
    Assert.notNull("dependencies", dependencies);

    return new Seed4JDeclaredSource(location, List.copyOf(dependencies));
  }
}
