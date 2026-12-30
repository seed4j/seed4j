package com.seed4j.server;

import com.seed4j.engine.Seed4JDeclaredSource;
import com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NullMarked;

/**
 * seed4j-core-modules declared by its local path (its classes on the test classpath) and its dependencies, loaded in its
 * own class loader like a source resolved from a Maven repository.
 */
public final class CoreModulesSource {

  private CoreModulesSource() {}

  public static Seed4JDeclaredSource declared() {
    return Seed4JDeclaredSource.path(path(), dependencies());
  }

  public static Path path() {
    return codeSource(Seed4JCoreModuleSlug.class);
  }

  public static List<Path> dependencies() {
    return List.of(codeSource(StringUtils.class), codeSource(NullMarked.class));
  }

  private static Path codeSource(Class<?> type) {
    try {
      return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI());
    } catch (URISyntaxException e) {
      throw new IllegalStateException(e);
    }
  }
}
