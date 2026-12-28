package com.seed4j.module.infrastructure.secondary.source;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.module.domain.docker.DockerImageVersion;
import com.seed4j.module.domain.javadependency.JavaDependencyVersion;
import com.seed4j.module.domain.nodejs.NodePackage;
import com.seed4j.shared.error.domain.GeneratorException;
import org.junit.jupiter.api.Test;

@UnitTest
class VersionsFilesTest {

  @Test
  void shouldReadMavenVersions() {
    String pom = """
    <properties>
      <spring-boot.version>4.0.0</spring-boot.version>
      <json-web-token.version>0.12.6</json-web-token.version>
    </properties>
    """;

    assertThat(VersionsFiles.maven(pom)).containsExactly(
      new JavaDependencyVersion("spring-boot", "4.0.0"),
      new JavaDependencyVersion("json-web-token", "0.12.6")
    );
  }

  @Test
  void shouldReadGradleVersionCatalogVersions() {
    String catalog = """
    [versions]
    spring-boot = "4.0.0"

    [libraries.spring-boot-starter]
    name = "spring-boot-starter"
    group = "org.springframework.boot"
    """;

    assertThat(VersionsFiles.gradleVersionCatalog(catalog)).containsExactly(new JavaDependencyVersion("spring-boot", "4.0.0"));
  }

  @Test
  void shouldFailOnInvalidGradleVersionCatalog() {
    assertThatThrownBy(() -> VersionsFiles.gradleVersionCatalog("[versions"))
      .isInstanceOf(GeneratorException.class)
      .hasMessage("Your gradle/libs.versions.toml file is invalid");
  }

  @Test
  void shouldReadNpmDevDependenciesAndDependencies() {
    String packageJson = """
    {
      "dependencies": { "vue": "3.5.0" },
      "devDependencies": {
        "vite": "7.0.0",
        "typescript": "5.9.0"
      }
    }
    """;

    assertThat(VersionsFiles.npm(packageJson)).containsExactly(
      new NodePackage("vite", "7.0.0"),
      new NodePackage("typescript", "5.9.0"),
      new NodePackage("vue", "3.5.0")
    );
  }

  @Test
  void shouldReadNpmFileWithoutDependencies() {
    assertThat(VersionsFiles.npm("{ \"name\": \"empty\" }")).isEmpty();
  }

  @Test
  void shouldReadDockerVersionsAndIgnoreInvalidLines() {
    String dockerfile = """
    FROM invalid
     FROM mysql:8.0.29
    FROM postgres:14.3
    """;

    assertThat(VersionsFiles.docker(dockerfile)).containsExactly(
      new DockerImageVersion("mysql", "8.0.29"),
      new DockerImageVersion("postgres", "14.3")
    );
  }
}
