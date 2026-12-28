package com.seed4j.module.domain.resource;

import com.seed4j.module.domain.nodejs.NodePackagesVersionSource;
import com.seed4j.module.domain.nodejs.NodePackagesVersionSourceFactory;
import com.seed4j.shared.error.domain.Assert;
import com.seed4j.shared.error.domain.GeneratorException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * The versions files declared by a {@link Seed4JDependenciesVersionsProvider}. Each file is optional.
 */
public final class Seed4JDependenciesVersions {

  private final Optional<String> maven;
  private final Optional<String> gradleVersionCatalog;
  private final Optional<String> docker;
  private final Map<NodePackagesVersionSource, String> npm;

  private Seed4JDependenciesVersions(Builder builder) {
    maven = Optional.ofNullable(builder.maven);
    gradleVersionCatalog = Optional.ofNullable(builder.gradleVersionCatalog);
    docker = Optional.ofNullable(builder.docker);
    npm = Collections.unmodifiableMap(new LinkedHashMap<>(builder.npm));
  }

  public static Builder builder() {
    return new Builder();
  }

  /**
   * @return The Maven pom whose {@code <x.version>} properties give the Java dependencies versions
   */
  public Optional<String> maven() {
    return maven;
  }

  /**
   * @return The Gradle version catalog giving the Java dependencies and plugins versions
   */
  public Optional<String> gradleVersionCatalog() {
    return gradleVersionCatalog;
  }

  /**
   * @return The Dockerfile whose {@code FROM image:tag} lines give the Docker images versions
   */
  public Optional<String> docker() {
    return docker;
  }

  /**
   * @return The package.json files, by versions source, in declaration order
   */
  public Map<NodePackagesVersionSource, String> npm() {
    return npm;
  }

  public static final class Builder {

    private @Nullable String maven;
    private @Nullable String gradleVersionCatalog;
    private @Nullable String docker;
    private final Map<NodePackagesVersionSource, String> npm = new LinkedHashMap<>();

    private Builder() {}

    /**
     * @param path
     *          resource path of a Maven pom whose {@code <x.version>} properties give the Java dependencies versions
     */
    public Builder maven(String path) {
      Assert.notBlank("path", path);

      maven = path;

      return this;
    }

    /**
     * @param path
     *          resource path of a Gradle version catalog ({@code libs.versions.toml})
     */
    public Builder gradleVersionCatalog(String path) {
      Assert.notBlank("path", path);

      gradleVersionCatalog = path;

      return this;
    }

    /**
     * @param path
     *          resource path of a Dockerfile whose {@code FROM image:tag} lines give the Docker images versions
     */
    public Builder docker(String path) {
      Assert.notBlank("path", path);

      docker = path;

      return this;
    }

    /**
     * @param source
     *          versions source your modules use to get these versions
     * @param path
     *          resource path of a package.json whose {@code dependencies} and {@code devDependencies} give the versions
     */
    public Builder npm(NodePackagesVersionSource source, String path) {
      Assert.notNull("source", source);
      Assert.notBlank("path", path);

      if (npm.containsKey(source)) {
        throw GeneratorException.technicalError("npm versions source declared twice: " + source);
      }
      npm.put(source, path);

      return this;
    }

    /**
     * @param source
     *          versions source your modules use to get these versions
     * @param path
     *          resource path of a package.json whose {@code dependencies} and {@code devDependencies} give the versions
     */
    public Builder npm(NodePackagesVersionSourceFactory source, String path) {
      Assert.notNull("source", source);

      return npm(source.build(), path);
    }

    public Seed4JDependenciesVersions build() {
      return new Seed4JDependenciesVersions(this);
    }
  }
}
