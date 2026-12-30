package com.seed4j.engine.sourcesresolution;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.seed4j.engine.Seed4JSourcesResolution;
import com.seed4j.engine.source.SourceJars;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * A Maven local repository built in a test folder, read offline: the resolution tests never use the network nor the
 * settings of the user.
 */
public final class TestRepository {

  private final Path folder;

  private TestRepository(Path folder) {
    this.folder = folder;
  }

  public static TestRepository in(Path folder) {
    return new TestRepository(folder);
  }

  public Path localRepository() {
    return folder.resolve("repository");
  }

  /**
   * Installs the given jar with a pom whose {@code <project>} holds the given XML (dependencies, properties...).
   */
  public Path install(String coordinate, Path jar, String pomContent) {
    String[] parts = coordinate.split(":");
    Path artifactFolder = localRepository().resolve(parts[0].replace('.', '/')).resolve(parts[1]).resolve(parts[2]);
    String baseName = parts[1] + "-" + parts[2];

    try {
      Files.createDirectories(artifactFolder);
      Files.copy(jar, artifactFolder.resolve(baseName + ".jar"));
      Files.writeString(artifactFolder.resolve(baseName + ".pom"), pom(parts, pomContent), UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }

    return artifactFolder.resolve(baseName + ".jar");
  }

  /**
   * Installs a pom without jar (a parent), whose {@code <project>} holds the given XML.
   */
  public void installPom(String coordinate, String pomContent) {
    String[] parts = coordinate.split(":");
    Path artifactFolder = localRepository().resolve(parts[0].replace('.', '/')).resolve(parts[1]).resolve(parts[2]);

    try {
      Files.createDirectories(artifactFolder);
      Files.writeString(artifactFolder.resolve(parts[1] + "-" + parts[2] + ".pom"), pom(parts, pomContent), UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * Installs a jar holding only a marker resource.
   */
  public Path installLibrary(String coordinate, String pomContent) {
    Path jar = SourceJars.jar(folder, coordinate.replace(':', '_') + ".jar", Map.of(), Map.of("marker.txt", coordinate));

    return install(coordinate, jar, pomContent);
  }

  public static String dependency(String coordinate, String scope) {
    String[] parts = coordinate.split(":");

    return """
    <dependency>
      <groupId>%s</groupId>
      <artifactId>%s</artifactId>
      <version>%s</version>
      <scope>%s</scope>
    </dependency>
    """.formatted(parts[0], parts[1], parts[2], scope);
  }

  public static String dependencies(String... dependencies) {
    return "<dependencies>" + String.join("", dependencies) + "</dependencies>";
  }

  public Seed4JSourcesResolution resolution() {
    return Seed4JSourcesResolution.defaults()
      .settings(settings("<settings/>"))
      .localRepository(localRepository())
      .offline(true)
      .cacheFolder(folder.resolve("cache"));
  }

  /**
   * Offline, without local repository in the options: the one of the settings is used.
   */
  public Seed4JSourcesResolution resolutionWithSettingsLocalRepository() {
    return Seed4JSourcesResolution.defaults()
      .settings(settings("<settings><localRepository>%s</localRepository></settings>".formatted(localRepository())))
      .offline(true)
      .cacheFolder(folder.resolve("cache"));
  }

  public Seed4JSourcesResolution resolutionWithMirror(String id, String url) {
    return resolution().settings(
      settings(
        """
        <settings>
          <mirrors>
            <mirror>
              <id>%s</id>
              <url>%s</url>
              <mirrorOf>*</mirrorOf>
            </mirror>
          </mirrors>
        </settings>
        """.formatted(id, url)
      )
    );
  }

  private Path settings(String content) {
    Path settings = folder.resolve("settings-" + Integer.toHexString(content.hashCode()) + ".xml");

    try {
      Files.writeString(settings, content, UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }

    return settings;
  }

  private static String pom(String[] parts, String content) {
    return """
    <project xmlns="http://maven.apache.org/POM/4.0.0">
      <modelVersion>4.0.0</modelVersion>
      <groupId>%s</groupId>
      <artifactId>%s</artifactId>
      <version>%s</version>
      %s
    </project>
    """.formatted(parts[0], parts[1], parts[2], content);
  }
}
