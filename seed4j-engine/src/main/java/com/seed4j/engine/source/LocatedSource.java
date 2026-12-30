package com.seed4j.engine.source;

import com.seed4j.api.error.Assert;
import java.nio.file.Path;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A module source to load, found on the disk: its jar or classes folder and the ones of its dependencies.
 *
 * @param name
 *          the name of the source in the errors and logs, by default the real path of its location
 * @param location
 *          the jar or the classes folder of the source
 * @param dependencies
 *          the jars and folders of its dependencies
 */
public record LocatedSource(@Nullable String name, Path location, List<Path> dependencies) {
  public LocatedSource {
    Assert.notNull("location", location);
    Assert.notNull("dependencies", dependencies);

    dependencies = List.copyOf(dependencies);
  }

  /**
   * A source declared by its path, named by the real path of its location.
   */
  public static LocatedSource local(Path location, List<Path> dependencies) {
    return new LocatedSource(null, location, dependencies);
  }

  /**
   * A source resolved from a coordinate, named by this coordinate.
   */
  public static LocatedSource resolved(String name, Path jar, List<Path> dependencies) {
    Assert.notBlank("name", name);

    return new LocatedSource(name, jar, dependencies);
  }
}
