package com.seed4j.module.infrastructure.secondary.source;

import com.seed4j.module.domain.docker.DockerImageVersion;
import com.seed4j.module.domain.javadependency.JavaDependencyVersion;
import com.seed4j.module.domain.nodejs.NodePackage;
import com.seed4j.module.infrastructure.secondary.javadependency.gradle.VersionsCatalog;
import com.seed4j.shared.error.domain.GeneratorException;
import com.seed4j.shared.generation.domain.ExcludeFromGeneratedCodeCoverage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Reads the versions out of the versions files formats.
 */
public final class VersionsFiles {

  private static final Pattern MAVEN_VERSIONS_PATTERN = Pattern.compile("<([^>]+)\\.version>([^>]+)</");
  private static final Pattern NPM_DEV_DEPENDENCIES_PATTERN = Pattern.compile("\"devDependencies\"\\s*:\\s*\\{([^}]*)}", Pattern.DOTALL);
  private static final Pattern NPM_DEPENDENCIES_PATTERN = Pattern.compile("\"dependencies\"\\s*:\\s*\\{([^}]*)}", Pattern.DOTALL);
  private static final Pattern NPM_PACKAGES_PATTERN = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]+)\"", Pattern.DOTALL);
  private static final String DOCKER_FROM = "from ";

  private VersionsFiles() {}

  public static List<JavaDependencyVersion> maven(String content) {
    return MAVEN_VERSIONS_PATTERN.matcher(content)
      .results()
      .map(result -> new JavaDependencyVersion(result.group(1), result.group(2)))
      .toList();
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "The error handling is an hard to test implementation detail")
  static List<JavaDependencyVersion> gradleVersionCatalog(String content) {
    try {
      Path catalog = Files.createTempFile("seed4j-versions", ".toml");
      try {
        Files.writeString(catalog, content);
        return List.copyOf(new VersionsCatalog(catalog).retrieveVersions());
      } finally {
        Files.deleteIfExists(catalog);
      }
    } catch (IOException e) {
      throw GeneratorException.technicalError("Error reading a Gradle version catalog: " + e.getMessage(), e);
    }
  }

  static Collection<NodePackage> npm(String content) {
    return Stream.concat(npmPackagesIn(content, NPM_DEV_DEPENDENCIES_PATTERN), npmPackagesIn(content, NPM_DEPENDENCIES_PATTERN)).toList();
  }

  private static Stream<NodePackage> npmPackagesIn(String content, Pattern pattern) {
    Matcher dependencies = pattern.matcher(content);

    if (dependencies.find()) {
      return NPM_PACKAGES_PATTERN.matcher(dependencies.group(1))
        .results()
        .map(result -> new NodePackage(result.group(1), result.group(2)));
    }

    return Stream.of();
  }

  static List<DockerImageVersion> docker(String content) {
    return Stream.of(content.split("[\r\n]"))
      .map(String::trim)
      .map(line -> line.toLowerCase(Locale.ROOT))
      .map(VersionsFiles::toDockerImage)
      .flatMap(Optional::stream)
      .toList();
  }

  private static Optional<DockerImageVersion> toDockerImage(String line) {
    int versionSeparatorIndex = line.lastIndexOf(':');

    if (versionSeparatorIndex == -1) {
      return Optional.empty();
    }

    return Optional.of(
      new DockerImageVersion(line.substring(DOCKER_FROM.length(), versionSeparatorIndex), line.substring(versionSeparatorIndex + 1))
    );
  }
}
