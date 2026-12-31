package com.seed4j.modules.server.springboot.seed4jextension;

import static com.seed4j.test.Seed4JModulesAssertions.ModuleFile;
import static com.seed4j.test.Seed4JModulesAssertions.assertThatModuleWithFiles;
import static com.seed4j.test.Seed4JModulesAssertions.file;
import static com.seed4j.test.Seed4JModulesAssertions.pomFile;
import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JExtensionModuleFactoryTest {

  private static final Seed4JExtensionModuleFactory factory = new Seed4JExtensionModuleFactory();

  @Test
  void shouldBuildModule() {
    Seed4JModule module = factory.buildModule(properties());

    // @formatter:off
    assertThatModuleWithFiles(module, pomFile(), mainAppFile())
      .hasFile("pom.xml")
        .notContaining("<artifactId>approvaltests</artifactId>")
        .containing("<artifactId>auto-service-annotations</artifactId>")
        .containing("<artifactId>auto-service</artifactId>")
        .containing(
          """
              <dependency>
                <groupId>com.seed4j</groupId>
                <artifactId>seed4j-test</artifactId>
                <version>${seed4j.version}</version>
                <scope>test</scope>
              </dependency>
          """
        )
        .and()
      .hasFile("documentation/module-creation.md")
        .containing("- coordinate: com.seed4j.growth:my-app:<your extension version>")
        .containing("import static com.seed4j.growth.shared.slug.domain.MyAppModuleSlug.MY_MODULE;")
        .notContaining(".*;")
        .and()
      .hasFile("src/test/java/com/seed4j/growth/cucumber/CucumberTest.java")
        .containing("import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;")
        .notContaining("Constants.*")
        .containing("key = GLUE_PROPERTY_NAME, value = \"com.seed4j.growth, com.seed4j.test.cucumber\"")
        .and()
      .hasPrefixedFiles("src/main/java/com/seed4j/growth/shared/slug", "package-info.java", "domain/MyAppFeatureSlug.java", "domain/MyAppModuleSlug.java")
      .hasPrefixedFiles(
        "src/main/java/com/seed4j/growth/shared/dependencies",
        "package-info.java",
        "domain/MyAppNodePackagesVersionSource.java",
        "infrastructure/secondary/MyAppDependenciesVersions.java"
      )
      .hasFile("src/main/java/com/seed4j/growth/shared/dependencies/infrastructure/secondary/MyAppDependenciesVersions.java")
        .containing("@AutoService(Seed4JDependenciesVersionsProvider.class)")
        .containing("DEPENDENCIES = \"/generator/my-app-dependencies/\"")
        .containing(".maven(DEPENDENCIES + \"pom.xml\")")
        .containing(".npm(MY_APP, DEPENDENCIES + \"my-app/package.json\")")
        .and()
      .hasFiles("src/test/java/com/seed4j/growth/shared/dependencies/infrastructure/secondary/MyAppDependenciesVersionsTest.java")
      .hasFile("src/main/java/com/seed4j/growth/shared/dependencies/domain/MyAppNodePackagesVersionSource.java")
        .containing(
        """
        MY_APP("my-app");
        """
        )
        .and()
      .hasPrefixedFiles(
        "src/main/resources/generator/my-app-dependencies",
        "my-app/package.json",
        "pom.xml"
      )
      .hasFiles("src/test/features/.gitkeep");
    // @formatter:on
  }

  @Test
  void shouldDependOnSeed4JApi() {
    Seed4JModule module = factory.buildModule(properties());

    // @formatter:off
    assertThatModuleWithFiles(module, pomFile(), mainAppFile())
      .hasFile("pom.xml")
        .containing("<seed4j-api.version>" + seed4jApiVersion() + "</seed4j-api.version>")
        .containing(
          """
              <dependency>
                <groupId>com.seed4j</groupId>
                <artifactId>seed4j-api</artifactId>
                <version>${seed4j-api.version}</version>
                <scope>provided</scope>
              </dependency>
          """
        );
    // @formatter:on
  }

  @Test
  void shouldNotDependOnSeed4JServer() {
    Seed4JModule module = factory.buildModule(properties());

    // @formatter:off
    assertThatModuleWithFiles(module, pomFile(), mainAppFile())
      .hasFile("pom.xml")
        .notContaining("seed4j-server")
        .and()
      .hasFile("src/main/java/com/seed4j/growth/MyAppApp.java")
        .notContaining("Seed4JApp")
        .and()
      .doNotHaveFiles("tests-ci/start.sh", "tests-ci/generate.sh", "src/main/resources/config/application.yml");
    // @formatter:on
  }

  private static Seed4JModuleProperties properties() {
    return Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest())
      .basePackage("com.seed4j.growth")
      .projectBaseName("myApp")
      .build();
  }

  private static String seed4jApiVersion() {
    try {
      Matcher version = Pattern.compile("<seed4j-api.version>([^<]++)</seed4j-api.version>").matcher(
        Files.readString(Path.of("../pom.xml"))
      );
      assertThat(version.find()).as("seed4j-api.version in the parent pom").isTrue();

      return version.group(1);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private ModuleFile mainAppFile() {
    return file("src/test/resources/projects/files/MainApp.java", "src/main/java/com/seed4j/growth/MyAppApp.java");
  }
}
