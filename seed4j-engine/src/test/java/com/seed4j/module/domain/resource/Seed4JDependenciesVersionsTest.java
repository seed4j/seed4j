package com.seed4j.module.domain.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import com.seed4j.UnitTest;
import com.seed4j.module.domain.nodejs.NodePackagesVersionSource;
import com.seed4j.shared.error.domain.GeneratorException;
import com.seed4j.shared.error.domain.MissingMandatoryValueException;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JDependenciesVersionsTest {

  @Test
  void shouldBuildEmptyDeclaration() {
    Seed4JDependenciesVersions versions = Seed4JDependenciesVersions.builder().build();

    assertThat(versions.maven()).isEmpty();
    assertThat(versions.gradleVersionCatalog()).isEmpty();
    assertThat(versions.docker()).isEmpty();
    assertThat(versions.npm()).isEmpty();
  }

  @Test
  void shouldDeclareAllFiles() {
    Seed4JDependenciesVersions versions = Seed4JDependenciesVersions.builder()
      .maven("/generator/my-ext-dependencies/pom.xml")
      .gradleVersionCatalog("/generator/my-ext-dependencies/libs.versions.toml")
      .docker("/generator/my-ext-dependencies/Dockerfile")
      .npm(new NodePackagesVersionSource("my-ext"), "/generator/my-ext-dependencies/my-ext/package.json")
      .npm(() -> new NodePackagesVersionSource("other"), "/generator/my-ext-dependencies/other/package.json")
      .build();

    assertThat(versions.maven()).contains("/generator/my-ext-dependencies/pom.xml");
    assertThat(versions.gradleVersionCatalog()).contains("/generator/my-ext-dependencies/libs.versions.toml");
    assertThat(versions.docker()).contains("/generator/my-ext-dependencies/Dockerfile");
    assertThat(versions.npm()).containsExactly(
      entry(new NodePackagesVersionSource("my-ext"), "/generator/my-ext-dependencies/my-ext/package.json"),
      entry(new NodePackagesVersionSource("other"), "/generator/my-ext-dependencies/other/package.json")
    );
  }

  @Test
  void shouldNotDeclareTwiceTheSameNpmSource() {
    var builder = Seed4JDependenciesVersions.builder().npm(new NodePackagesVersionSource("a"), "/a/package.json");

    assertThatThrownBy(() -> builder.npm(new NodePackagesVersionSource("a"), "/b/package.json")).isInstanceOf(GeneratorException.class);
  }

  @Test
  void shouldNotBuildWithBlankPath() {
    var builder = Seed4JDependenciesVersions.builder();

    assertThatThrownBy(() -> builder.maven(" ")).isInstanceOf(MissingMandatoryValueException.class);
  }

  @Test
  void shouldHaveCommonNpmSource() {
    assertThat(NodePackagesVersionSource.COMMON).isEqualTo(new NodePackagesVersionSource("common"));
  }
}
