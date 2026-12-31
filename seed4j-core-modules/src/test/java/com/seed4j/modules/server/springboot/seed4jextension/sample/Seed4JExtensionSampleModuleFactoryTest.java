package com.seed4j.modules.server.springboot.seed4jextension.sample;

import static com.seed4j.test.Seed4JModulesAssertions.ModuleFile;
import static com.seed4j.test.Seed4JModulesAssertions.assertThatModuleWithFiles;
import static com.seed4j.test.Seed4JModulesAssertions.file;
import static com.seed4j.test.Seed4JModulesAssertions.pomFile;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JExtensionSampleModuleFactoryTest {

  private static final String EXTENSION_TEMPLATES = "src/main/resources/generator/server/springboot/seed4j-extension/";

  private static final Seed4JExtensionSampleModuleFactory factory = new Seed4JExtensionSampleModuleFactory();

  @Test
  void shouldBuildModule() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest())
      .basePackage("com.seed4j.growth")
      .projectBaseName("myApp")
      .build();

    Seed4JModule module = factory.buildModule(properties);

    // @formatter:off
    assertThatModuleWithFiles(module, pomFile(), moduleSlugFile(), versionsPomFile())
      .hasFile("src/main/java/com/seed4j/growth/shared/slug/domain/MyAppModuleSlug.java")
        .containing("""
          SAMPLE("my-app-sample", Seed4JModuleRank.RANK_D),
          // e.g.: MY_MODULE("my-module", Seed4JModuleRank.RANK_B),
        """)
        .and()
      .hasFile("src/main/resources/generator/my-app-dependencies/pom.xml")
        .containing("""
            <!-- Version slugs of dependencies added by seed4j modules should be declared here -->
            <spring-boot-startup-report.version>0.2.0</spring-boot-startup-report.version>
        """)
        .containing("""
              <!-- Dependencies that will be added by seed4j modules should be declared here -->
              <dependency>
                <groupId>com.maciejwalkowiak.spring</groupId>
                <artifactId>spring-boot-startup-report</artifactId>
                <version>${spring-boot-startup-report.version}</version>
                <optional>true</optional>
              </dependency>
        """)
        .and()
      .hasFile("src/main/java/com/seed4j/growth/sample/MyAppSampleModuleFactory.java")
        .containing("class MyAppSampleModuleFactory {")
        .containing("from(\"my-app/sample\")")
        .containing("SOURCE.file(\"banner.txt\")")
        .containing(".versionSlug(\"spring-boot-startup-report\")")
        .and()
      .hasFile("src/main/java/com/seed4j/growth/sample/MyAppSampleModuleResource.java")
        .containing("@AutoService(Seed4JModuleResourceProvider.class)")
        .containing("import static com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug.SPRING_BOOT;")
        .containing(".addDependency(SPRING_BOOT)")
        .and()
      .hasFiles(
        "src/main/java/com/seed4j/growth/sample/package-info.java",
        "src/main/resources/generator/my-app/sample/banner.txt"
      )
      .hasFile("src/test/java/com/seed4j/growth/sample/MyAppSampleModuleFactoryTest.java")
        .containing("new MyAppSampleModuleFactory()")
        .and()
      .hasFile("src/test/features/sample.feature")
        .containing("When I apply \"my-app-sample\" module to default project with maven file")
        .and()
      .hasFile("pom.xml")
        .containing(
          """
              <dependency>
                <groupId>com.seed4j</groupId>
                <artifactId>seed4j-core-modules</artifactId>
                <version>${seed4j.version}</version>
                <classifier>toolkit</classifier>
              </dependency>
          """
        )
        .containing(
          """
              <dependency>
                <groupId>com.seed4j</groupId>
                <artifactId>seed4j-core-modules</artifactId>
                <version>${seed4j.version}</version>
                <scope>test</scope>
              </dependency>
          """
        );
    // @formatter:on
  }

  private static ModuleFile moduleSlugFile() {
    return file(
      EXTENSION_TEMPLATES + "main/shared/slug/domain/ModuleSlug.java.mustache",
      "src/main/java/com/seed4j/growth/shared/slug/domain/MyAppModuleSlug.java"
    );
  }

  private static ModuleFile versionsPomFile() {
    return file(EXTENSION_TEMPLATES + "pom.xml.mustache", "src/main/resources/generator/my-app-dependencies/pom.xml");
  }
}
