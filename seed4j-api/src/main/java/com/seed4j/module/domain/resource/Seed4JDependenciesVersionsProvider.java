package com.seed4j.module.domain.resource;

/**
 * Declares the files holding the versions of the dependencies your modules add to generated projects.
 *
 * <p>
 * Implementations must be public, have a public no-argument constructor and be registered as a
 * {@link java.util.ServiceLoader} service, for example with {@code @AutoService(Seed4JDependenciesVersionsProvider.class)}.
 * Declare one provider for your extension. The paths are resources of your jar.
 * </p>
 *
 * <p>
 * Your modules get the versions of your files first; a version you do not declare is taken from the other extensions and
 * from seed4j-core-modules.
 * </p>
 *
 * <pre>{@code
 * @AutoService(Seed4JDependenciesVersionsProvider.class)
 * public class MyExtensionDependenciesVersions implements Seed4JDependenciesVersionsProvider {
 *
 *   @Override
 *   public Seed4JDependenciesVersions get() {
 *     return Seed4JDependenciesVersions.builder()
 *       .maven("/generator/my-ext-dependencies/pom.xml")
 *       .npm(new NodePackagesVersionSource("my-ext"), "/generator/my-ext-dependencies/my-ext/package.json")
 *       .build();
 *   }
 * }
 * }</pre>
 */
@FunctionalInterface
public interface Seed4JDependenciesVersionsProvider {
  /**
   * Get the declared versions files.
   *
   * @return The declared versions files
   */
  Seed4JDependenciesVersions get();
}
