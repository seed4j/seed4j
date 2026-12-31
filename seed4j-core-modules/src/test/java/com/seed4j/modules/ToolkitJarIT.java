package com.seed4j.modules;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.api.resource.Seed4JDependenciesVersionsProvider;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class ToolkitJarIT {

  private static final Path JAR = toolkitJar();
  private static final JavaClasses CLASSES = importClasses();

  @Test
  void shouldContainToolkitClasses() {
    assertThat(entries()).contains(
      "com/seed4j/modules/shared/slug/Seed4JCoreModuleSlug.class",
      "com/seed4j/modules/shared/slug/Seed4JCoreFeatureSlug.class",
      "com/seed4j/modules/shared/readme/ReadmeShortcuts.class",
      "com/seed4j/modules/shared/lintstaged/LintStagedShortcuts.class",
      "com/seed4j/modules/server/springboot/database/common/DatasourceModuleFactory.class",
      "com/seed4j/modules/server/springboot/database/common/DatasourceProperties.class",
      "com/seed4j/modules/server/logback/LogbackShortcuts.class",
      "com/seed4j/modules/server/sample/common/BeersDomainShortcuts.class",
      "com/seed4j/modules/typescript/common/EslintShortcuts.class",
      "generator/server/springboot/database/datasource/databaseType.md.mustache"
    );
  }

  @Test
  void shouldNotContainProviders() {
    assertThat(entries()).noneMatch(entry -> entry.startsWith("META-INF/services/"));
    noClasses()
      .should()
      .beAssignableTo(Seed4JModuleResourceProvider.class)
      .orShould()
      .beAssignableTo(Seed4JDependenciesVersionsProvider.class)
      .because("the toolkit is embedded by extensions: its providers would be loaded twice")
      .check(CLASSES);
  }

  @Test
  void shouldOnlyDependOnToolkitApiAndLibraries() {
    Set<String> toolkitClasses = CLASSES.stream().map(JavaClass::getName).collect(Collectors.toSet());

    classes()
      .should()
      .onlyDependOnClassesThat(
        DescribedPredicate.describe(
          "belong to the toolkit, the JDK, seed4j-api, jspecify or commons-lang3",
          (JavaClass type) ->
            toolkitClasses.contains(type.getName())
            || type.isPrimitive()
            || type.isArray()
            || Stream.of("java.", "com.seed4j.api.", "org.jspecify.", "org.apache.commons.lang3.").anyMatch(type.getName()::startsWith)
        )
      )
      .because("an extension embeds the toolkit without seed4j-core-modules")
      .check(CLASSES);
  }

  private static List<String> entries() {
    try (JarFile jar = new JarFile(JAR.toFile())) {
      return jar.stream().map(JarEntry::getName).toList();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static JavaClasses importClasses() {
    try (JarFile jar = new JarFile(JAR.toFile())) {
      return new ClassFileImporter().importJar(jar);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static Path toolkitJar() {
    try (Stream<Path> files = Files.list(Path.of("target"))) {
      return files
        .filter(file -> file.getFileName().toString().endsWith("-toolkit.jar"))
        .findFirst()
        .orElseThrow(() -> new AssertionError("No toolkit jar in target: run the package phase"));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
