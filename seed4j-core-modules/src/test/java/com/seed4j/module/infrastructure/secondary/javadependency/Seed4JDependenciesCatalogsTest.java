package com.seed4j.module.infrastructure.secondary.javadependency;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.module.domain.javadependency.JavaDependenciesVersions;
import com.seed4j.module.domain.javadependency.JavaDependencyVersion;
import com.seed4j.module.infrastructure.secondary.javadependency.gradle.VersionsCatalog;
import com.seed4j.module.infrastructure.secondary.source.VersionsFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JDependenciesCatalogsTest {

  @Test
  void shouldNotDeclareGradleCatalogVersionsAlsoDeclaredInMavenCatalog() throws IOException {
    JavaDependenciesVersions mavenVersions = new JavaDependenciesVersions(
      VersionsFiles.maven(Files.readString(Path.of("src/main/resources/generator/dependencies/pom.xml")))
    );
    VersionsCatalog gradleCatalog = new VersionsCatalog(Path.of("src/main/resources/generator/dependencies/gradle/libs.versions.toml"));

    assertThat(gradleCatalog.retrieveVersions())
      .map(JavaDependencyVersion::slug)
      .filteredOn(slug -> catchThrowable(() -> mavenVersions.get(slug)) == null)
      .as("Versions declared in both Maven and Gradle catalogs: one silently overrides the other for every generated project")
      .isEmpty();
  }
}
