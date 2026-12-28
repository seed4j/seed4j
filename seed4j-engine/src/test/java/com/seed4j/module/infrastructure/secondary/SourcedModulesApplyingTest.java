package com.seed4j.module.infrastructure.secondary;

import static com.seed4j.module.domain.Seed4JModule.artifactId;
import static com.seed4j.module.domain.Seed4JModule.from;
import static com.seed4j.module.domain.Seed4JModule.groupId;
import static com.seed4j.module.domain.Seed4JModule.moduleBuilder;
import static com.seed4j.module.domain.Seed4JModule.to;
import static com.seed4j.module.domain.Seed4JModule.versionSlug;
import static com.seed4j.module.domain.Seed4JModulesFixture.propertiesBuilder;
import static com.seed4j.module.infrastructure.secondary.source.SourceFolders.sourceWith;
import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import com.seed4j.module.domain.Seed4JModule;
import com.seed4j.module.domain.resource.Seed4JDependenciesVersions;
import com.seed4j.module.infrastructure.secondary.source.Seed4JModuleSource;
import com.seed4j.module.infrastructure.secondary.source.Seed4JModuleSources;
import com.seed4j.module.infrastructure.secondary.source.Seed4JModuleSources.SourceContent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class SourcedModulesApplyingTest {

  private static final String POM = """
  <project>
    <properties>
      <spring-boot.version>%s</spring-boot.version>
    </properties>
  </project>
  """;

  @Test
  void shouldApplyModuleWithItsSourceVersionsAndTemplates(
    @TempDir Path core,
    @TempDir Path extension,
    @TempDir Path coreProject,
    @TempDir Path extensionProject
  ) throws IOException {
    Seed4JModuleSource coreSource = sourceWith(
      core,
      "/generator/dependencies/pom.xml",
      POM.formatted("4.0.0"),
      "/generator/sample/file.txt",
      "core content"
    );
    Seed4JModuleSource extensionSource = sourceWith(
      extension,
      "/extension/pom.xml",
      POM.formatted("4.1.0"),
      "/generator/sample/file.txt",
      "extension content"
    );
    Seed4JModuleSources sources = Seed4JModuleSources.of(
      List.of(
        new SourceContent(
          coreSource,
          List.of(),
          List.of(() -> Seed4JDependenciesVersions.builder().maven("/generator/dependencies/pom.xml").build())
        ),
        new SourceContent(
          extensionSource,
          List.of(),
          List.of(() -> Seed4JDependenciesVersions.builder().maven("/extension/pom.xml").build())
        )
      )
    );

    TestSeed4JModules.apply(module(extensionProject), sources, extensionSource.id());
    TestSeed4JModules.apply(module(coreProject), sources, coreSource.id());

    assertThat(extensionProject.resolve("file.txt")).hasContent("extension content");
    assertThat(Files.readString(extensionProject.resolve("pom.xml"))).contains("<spring-boot.version>4.1.0</spring-boot.version>");
    assertThat(coreProject.resolve("file.txt")).hasContent("core content");
    assertThat(Files.readString(coreProject.resolve("pom.xml"))).contains("<spring-boot.version>4.0.0</spring-boot.version>");
  }

  private static Seed4JModule module(Path project) throws IOException {
    Files.copy(Path.of("src/test/resources/projects/empty-maven/pom.xml"), project.resolve("pom.xml"));

    return moduleBuilder(propertiesBuilder(project.toString()).build())
      .files()
      .add(from("sample/file.txt"), to("file.txt"))
      .and()
      .javaDependencies()
      .addDependency(groupId("org.springframework.boot"), artifactId("spring-boot"), versionSlug("spring-boot"))
      .and()
      .build();
  }
}
