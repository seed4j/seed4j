package com.seed4j.module.infrastructure.secondary.source;

import static com.seed4j.module.infrastructure.secondary.source.SourceFolders.sourceWith;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ch.qos.logback.classic.Level;
import com.seed4j.Logs;
import com.seed4j.LogsSpy;
import com.seed4j.LogsSpyExtension;
import com.seed4j.UnitTest;
import com.seed4j.module.domain.javabuild.VersionSlug;
import com.seed4j.module.domain.nodejs.NodePackagesVersionSource;
import com.seed4j.module.domain.resource.Seed4JDependenciesVersions;
import com.seed4j.module.domain.source.Seed4JModuleSourceId;
import com.seed4j.shared.error.domain.GeneratorException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
@ExtendWith(LogsSpyExtension.class)
class Seed4JSourcesVersionsTest {

  private static final NodePackagesVersionSource VUE = new NodePackagesVersionSource("vue");

  private static final Seed4JDependenciesVersions DECLARATION = Seed4JDependenciesVersions.builder()
    .maven("/generator/dependencies/pom.xml")
    .gradleVersionCatalog("/generator/dependencies/libs.versions.toml")
    .npm(VUE, "/generator/dependencies/vue/package.json")
    .docker("/generator/dependencies/Dockerfile")
    .build();

  @Logs
  private LogsSpy logs;

  @TempDir
  private Path coreFolder;

  @TempDir
  private Path otherFolder;

  @TempDir
  private Path extensionFolder;

  private Seed4JModuleSourceId core;
  private Seed4JModuleSourceId other;
  private Seed4JModuleSourceId extension;
  private Seed4JSourcesVersions versions;

  @BeforeEach
  void loadSources() {
    Seed4JModuleSource coreSource = sourceWith(
      coreFolder,
      "/generator/dependencies/pom.xml",
      "<spring-boot.version>4.0.0</spring-boot.version><only-in-core.version>1.0.0</only-in-core.version>",
      "/generator/dependencies/libs.versions.toml",
      "[versions]\ngradle-only = \"2.0.0\"\n",
      "/generator/dependencies/vue/package.json",
      "{ \"dependencies\": { \"vue\": \"3.5.0\", \"pinia\": \"3.0.0\" } }",
      "/generator/dependencies/Dockerfile",
      "FROM postgres:17.0\nFROM mysql:9.0\n"
    );
    Seed4JModuleSource otherSource = sourceWith(
      otherFolder,
      "/generator/dependencies/pom.xml",
      "<spring-boot.version>3.5.0</spring-boot.version>",
      "/generator/dependencies/libs.versions.toml",
      "[versions]\n",
      "/generator/dependencies/vue/package.json",
      "{ \"dependencies\": { \"vue\": \"3.4.0\" } }",
      "/generator/dependencies/Dockerfile",
      "FROM postgres:16.0\n"
    );
    Seed4JModuleSource extensionSource = sourceWith(
      extensionFolder,
      "/generator/dependencies/pom.xml",
      "<spring-boot.version>4.1.0</spring-boot.version>",
      "/generator/dependencies/libs.versions.toml",
      "[versions]\n",
      "/generator/dependencies/vue/package.json",
      "{ \"dependencies\": { \"vue\": \"3.6.0\" } }",
      "/generator/dependencies/Dockerfile",
      "FROM postgres:18.0\n"
    );
    core = coreSource.id();
    other = otherSource.id();
    extension = extensionSource.id();

    versions = new Seed4JSourcesVersions(
      Seed4JModuleSources.of(List.of(declaring(coreSource), declaring(otherSource), declaring(extensionSource)))
    );
  }

  @Test
  void shouldPreferOwnSourceVersion() {
    assertThat(versions.java(extension).get(new VersionSlug("spring-boot")).version().get()).isEqualTo("4.1.0");
    assertThat(versions.java(core).get(new VersionSlug("spring-boot")).version().get()).isEqualTo("4.0.0");
  }

  @Test
  void shouldUseOtherSourceVersionWhenMissingInOwn() {
    assertThat(versions.java(extension).get(new VersionSlug("only-in-core")).version().get()).isEqualTo("1.0.0");
    assertThat(versions.java(extension).get(new VersionSlug("gradle-only")).version().get()).isEqualTo("2.0.0");
  }

  @Test
  void shouldWarnOnConflictingVersionsInOtherSources() {
    versions.java(Seed4JModuleSourceId.UNKNOWN);

    logs.shouldHave(Level.WARN, "spring-boot", 1);
  }

  @Test
  void shouldNotWarnWhenOwnSourceDeclaresVersion() {
    versions.java(extension);

    logs.shouldNotHave(Level.WARN, "spring-boot");
  }

  @Test
  void shouldMemoizeVersionsBySource() {
    assertThat(versions.java(extension)).isSameAs(versions.java(extension));
    assertThat(versions.node(extension)).isSameAs(versions.node(extension));
    assertThat(versions.docker(extension)).isSameAs(versions.docker(extension));
  }

  @Test
  void shouldPreferOwnSourceNpmVersion() {
    assertThat(versions.node(extension).get("vue", VUE).get()).isEqualTo("3.6.0");
    assertThat(versions.node(extension).get("pinia", VUE).get()).isEqualTo("3.0.0");
    assertThat(versions.node(core).get("vue", VUE).get()).isEqualTo("3.5.0");
  }

  @Test
  void shouldWarnOnConflictingNpmVersionsInOtherSources() {
    versions.node(Seed4JModuleSourceId.UNKNOWN).get();

    logs.shouldHave(Level.WARN, "vue", 1);
  }

  @Test
  void shouldPreferOwnSourceDockerVersion() {
    assertThat(versions.docker(extension).get("postgres").version().get()).isEqualTo("18.0");
    assertThat(versions.docker(extension).get("mysql").version().get()).isEqualTo("9.0");
    assertThat(versions.docker(other).get("postgres").version().get()).isEqualTo("16.0");
  }

  @Test
  void shouldWarnOnConflictingDockerVersionsInOtherSources() {
    versions.docker(Seed4JModuleSourceId.UNKNOWN).get();

    logs.shouldHave(Level.WARN, "postgres", 1);
  }

  @Test
  void shouldFailOnMissingDeclaredFile(@TempDir Path empty) {
    Seed4JModuleSource source = sourceWith(empty);
    Seed4JModuleSources sources = Seed4JModuleSources.of(
      List.of(
        new Seed4JModuleSources.SourceContent(
          source,
          List.of(),
          List.of(() -> Seed4JDependenciesVersions.builder().maven("/generator/missing/pom.xml").build())
        )
      )
    );

    assertThatThrownBy(() -> new Seed4JSourcesVersions(sources))
      .isInstanceOf(GeneratorException.class)
      .hasMessageContaining("/generator/missing/pom.xml")
      .hasMessageContaining(source.id().value());
  }

  private static Seed4JModuleSources.SourceContent declaring(Seed4JModuleSource source) {
    return new Seed4JModuleSources.SourceContent(source, List.of(), List.of(() -> DECLARATION));
  }
}
