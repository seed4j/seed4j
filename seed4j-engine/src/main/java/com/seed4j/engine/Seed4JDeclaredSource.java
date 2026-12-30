package com.seed4j.engine;

import com.seed4j.api.error.Assert;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

/**
 * A module source given to the engine: a local jar or classes folder, or a Maven coordinate.
 */
public sealed interface Seed4JDeclaredSource permits Seed4JDeclaredSource.LocalSource, Seed4JDeclaredSource.MavenSource {
  /**
   * A source read from a local path.
   *
   * @param location
   *          the jar or the classes folder of the source
   * @param dependencies
   *          the jars and folders of the dependencies of the source, without seed4j-api, which the engine provides
   * @return The declared source
   */
  static LocalSource path(Path location, Collection<Path> dependencies) {
    Assert.notNull("dependencies", dependencies);

    return new LocalSource(location, List.copyOf(dependencies));
  }

  /**
   * A source resolved, with its dependencies, from the Maven repositories.
   *
   * @param coordinate
   *          {@code groupId:artifactId:version}
   * @return The declared source
   */
  static MavenSource coordinate(String coordinate) {
    Assert.notNull("coordinate", coordinate);

    String[] parts = coordinate.split(":", -1);
    if (parts.length != 3 || Stream.of(parts).anyMatch(String::isBlank)) {
      throw new InvalidCoordinateException(coordinate);
    }

    return new MavenSource(parts[0], parts[1], parts[2]);
  }

  /**
   * A local jar or classes folder.
   *
   * @param location
   *          the jar or the classes folder of the source
   * @param dependencies
   *          the jars and folders of the dependencies of the source, without seed4j-api, which the engine provides
   */
  record LocalSource(Path location, List<Path> dependencies) implements Seed4JDeclaredSource {
    public LocalSource {
      Assert.notNull("location", location);
      Assert.notNull("dependencies", dependencies);

      dependencies = List.copyOf(dependencies);
    }
  }

  /**
   * A Maven coordinate.
   *
   * @param groupId
   *          the group of the source
   * @param artifactId
   *          the artifact of the source
   * @param version
   *          the version of the source
   */
  record MavenSource(String groupId, String artifactId, String version) implements Seed4JDeclaredSource {
    public MavenSource {
      Assert.notBlank("groupId", groupId);
      Assert.notBlank("artifactId", artifactId);
      Assert.notBlank("version", version);
    }

    @Override
    public String toString() {
      return groupId + ":" + artifactId + ":" + version;
    }
  }
}
