package com.seed4j.engine.javabuild.gradle;

import static com.seed4j.TestFileUtils.content;
import static com.seed4j.TestFileUtils.contentNormalizingNewLines;
import static com.seed4j.TestFileUtils.projectFrom;
import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.buildProfileId;
import static com.seed4j.api.Seed4JModule.gradleCommunityPlugin;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.javaAnnotationProcessor;
import static com.seed4j.api.Seed4JModule.javaDependency;
import static com.seed4j.engine.apply.Seed4JEngineFixture.checkstyleGradlePlugin;
import static com.seed4j.engine.apply.Seed4JEngineFixture.checkstyleGradleProfilePlugin;
import static com.seed4j.engine.apply.Seed4JEngineFixture.checkstyleToolVersion;
import static com.seed4j.engine.apply.Seed4JEngineFixture.defaultVersionDependency;
import static com.seed4j.engine.apply.Seed4JEngineFixture.dependencyWithVersion;
import static com.seed4j.engine.apply.Seed4JEngineFixture.dependencyWithVersionAndExclusion;
import static com.seed4j.engine.apply.Seed4JEngineFixture.dockerGradlePluginDependency;
import static com.seed4j.engine.apply.Seed4JEngineFixture.emptyModuleContext;
import static com.seed4j.engine.apply.Seed4JEngineFixture.gitPropertiesGradleProfilePlugin;
import static com.seed4j.engine.apply.Seed4JEngineFixture.jsonWebTokenDependencyId;
import static com.seed4j.engine.apply.Seed4JEngineFixture.jsonWebTokenVersion;
import static com.seed4j.engine.apply.Seed4JEngineFixture.localBuildProfile;
import static com.seed4j.engine.apply.Seed4JEngineFixture.mavenBuildExtensionWithSlug;
import static com.seed4j.engine.apply.Seed4JEngineFixture.mavenEnforcerPlugin;
import static com.seed4j.engine.apply.Seed4JEngineFixture.nodeGradlePlugin;
import static com.seed4j.engine.apply.Seed4JEngineFixture.springBootDependencyId;
import static com.seed4j.engine.apply.Seed4JEngineFixture.springBootDependencyManagement;
import static com.seed4j.engine.apply.Seed4JEngineFixture.springBootStarterWebDependency;
import static com.seed4j.engine.apply.Seed4JEngineFixture.springBootVersion;
import static com.seed4j.engine.apply.Seed4JEngineFixture.springProfilesActiveProperty;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.EnumSource.Mode.EXCLUDE;

import com.seed4j.UnitTest;
import com.seed4j.api.Indentation;
import com.seed4j.api.buildproperties.BuildProperty;
import com.seed4j.api.buildproperties.PropertyKey;
import com.seed4j.api.buildproperties.PropertyValue;
import com.seed4j.api.file.TemplateRenderer;
import com.seed4j.api.gradleplugin.GradlePlugin;
import com.seed4j.api.javabuild.command.AddDirectJavaDependency;
import com.seed4j.api.javabuild.command.AddDirectMavenPlugin;
import com.seed4j.api.javabuild.command.AddGradleConfiguration;
import com.seed4j.api.javabuild.command.AddGradlePlugin;
import com.seed4j.api.javabuild.command.AddGradleTasksTestInstruction;
import com.seed4j.api.javabuild.command.AddJavaAnnotationProcessor;
import com.seed4j.api.javabuild.command.AddJavaBuildProfile;
import com.seed4j.api.javabuild.command.AddJavaDependencyManagement;
import com.seed4j.api.javabuild.command.AddMavenBuildExtension;
import com.seed4j.api.javabuild.command.AddMavenPluginManagement;
import com.seed4j.api.javabuild.command.RemoveDirectJavaDependency;
import com.seed4j.api.javabuild.command.RemoveJavaAnnotationProcessor;
import com.seed4j.api.javabuild.command.RemoveJavaDependencyManagement;
import com.seed4j.api.javabuild.command.SetBuildProperty;
import com.seed4j.api.javabuild.command.SetVersion;
import com.seed4j.api.javabuildprofile.BuildProfileActivation;
import com.seed4j.api.javabuildprofile.BuildProfileId;
import com.seed4j.api.javadependency.JavaAnnotationProcessor;
import com.seed4j.api.javadependency.JavaDependency;
import com.seed4j.api.javadependency.JavaDependencyScope;
import com.seed4j.api.javadependency.JavaDependencyType;
import com.seed4j.api.javadependency.JavaDependencyVersion;
import com.seed4j.api.properties.Seed4JProjectFolder;
import com.seed4j.engine.apply.FileSystemProjectFiles;
import com.seed4j.engine.apply.FileSystemReplacer;
import com.seed4j.engine.apply.FileSystemSeed4JModuleFiles;
import com.seed4j.engine.source.Seed4JModuleSources;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

@UnitTest
class GradleCommandHandlerTest {

  private static final FileSystemSeed4JModuleFiles files = new FileSystemSeed4JModuleFiles(
    new FileSystemProjectFiles(),
    Seed4JModuleSources.of(List.of()),
    TemplateRenderer.NOOP
  );
  private static final FileSystemReplacer fileReplacer = new FileSystemReplacer(TemplateRenderer.NOOP);

  @Test
  void shouldHandleInvalidTomlVersionCatalog() {
    Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-unreadable");

    assertThatThrownBy(() ->
      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer)
    ).isExactlyInstanceOf(InvalidTomlVersionCatalogException.class);
  }

  @Nested
  class HandleSetVersion {

    @Test
    void shouldAddVersionToMissingTomlVersionCatalogAnd() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty");

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new SetVersion(springBootVersion())
      );

      assertThat(versionCatalogContent(projectFolder)).contains(
        """
        [versions]
        spring-boot = "1.2.3"
        """
      );
    }

    @Test
    void shouldAddVersionToExistingTomlVersionCatalog() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new SetVersion(springBootVersion())
      );

      assertThat(versionCatalogContent(projectFolder)).contains(
        """
        [versions]
        spring-boot = "1.2.3"
        """
      );
    }

    @Test
    void shouldUpdateExistingProperty() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        projectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new SetVersion(new JavaDependencyVersion("jjwt", "0.12.0")));

      gradleCommandHandler.handle(new SetVersion(new JavaDependencyVersion("jjwt", "0.13.0")));

      assertThat(versionCatalogContent(projectFolder)).contains(
        """
        [versions]
        jjwt = "0.13.0"
        """
      );
    }
  }

  @Nested
  class HandleSetBuildProperty {

    @Nested
    class WithoutProfile {

      @Test
      void shouldAddPropertiesToBuildGradleFileWithoutProperties() {
        Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");

        new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
          new SetBuildProperty(new BuildProperty(new PropertyKey("spring-profiles-active"), new PropertyValue("local")))
        );

        assertThat(buildGradleContent(projectFolder)).contains(
          """
          extra.set("springProfilesActive", "local")
          // seed4j-needle-gradle-properties
          """
        );
      }

      @Test
      void shouldAddPropertiesToBuildGradleFileWithProperties() {
        Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-properties");

        new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
          new SetBuildProperty(springProfilesActiveProperty())
        );

        assertThat(buildGradleContent(projectFolder)).contains(
          """
          extra.set("javaVersion", "25")
          extra.set("springProfilesActive", "local")
          // seed4j-needle-gradle-properties
          """
        );
      }

      @Test
      void shouldUpdateExistingProperty() {
        Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-properties");
        GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
          Indentation.DEFAULT,
          projectFolder,
          emptyModuleContext(),
          files,
          fileReplacer
        );
        gradleCommandHandler.handle(new SetBuildProperty(springProfilesActiveProperty()));

        gradleCommandHandler.handle(
          new SetBuildProperty(new BuildProperty(new PropertyKey("spring.profiles.active"), new PropertyValue("dev")))
        );

        assertThat(buildGradleContent(projectFolder))
          .contains(
            """
            extra.set("springProfilesActive", "dev")
            // seed4j-needle-gradle-properties
            """
          )
          .doesNotContain(
            """
            extra.set("springProfilesActive", "local")\
            """
          );
      }

      @Test
      void shouldNotUpdateExistingPropertyWithSameValue() {
        Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-properties");
        GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
          Indentation.DEFAULT,
          projectFolder,
          emptyModuleContext(),
          files,
          fileReplacer
        );
        gradleCommandHandler.handle(new SetBuildProperty(springProfilesActiveProperty()));

        gradleCommandHandler.handle(new SetBuildProperty(springProfilesActiveProperty()));

        assertThat(buildGradleContent(projectFolder)).contains(
          """
          extra.set("springProfilesActive", "local")
          // seed4j-needle-gradle-properties
          """
        );
      }
    }

    @Nested
    class WithProfile {

      @Test
      void shouldNotAddPropertiesToGradleWithoutBuildGradleProfileFile() {
        Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");

        assertThatThrownBy(() ->
          new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
            new SetBuildProperty(springProfilesActiveProperty(), localBuildProfile())
          )
        ).isExactlyInstanceOf(MissingGradleProfileException.class);
      }

      @Test
      void shouldAddPropertiesToBuildGradleProfileFileWithoutProperties() {
        Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");

        new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
          new SetBuildProperty(springProfilesActiveProperty(), localBuildProfile())
        );

        assertThat(scriptPluginContent(projectFolder, localBuildProfile())).contains(
          """
          extra.set("springProfilesActive", "local")
          // seed4j-needle-gradle-properties
          """
        );
      }

      @Test
      void shouldAddPropertiesToBuildGradleProfileFileWithProperties() {
        Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile-and-properties");

        new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
          new SetBuildProperty(springProfilesActiveProperty(), localBuildProfile())
        );

        assertThat(scriptPluginContent(projectFolder, localBuildProfile())).contains(
          """
          extra.set("javaVersion", "25")
          extra.set("springProfilesActive", "local")
          // seed4j-needle-gradle-properties
          """
        );
      }

      @Test
      void shouldUpdateExistingProfileProperty() {
        Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile-and-properties");
        GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
          Indentation.DEFAULT,
          projectFolder,
          emptyModuleContext(),
          files,
          fileReplacer
        );
        gradleCommandHandler.handle(new SetBuildProperty(springProfilesActiveProperty(), localBuildProfile()));

        gradleCommandHandler.handle(
          new SetBuildProperty(new BuildProperty(new PropertyKey("spring.profiles.active"), new PropertyValue("dev")), localBuildProfile())
        );

        assertThat(scriptPluginContent(projectFolder, localBuildProfile()))
          .contains(
            """
            extra.set("springProfilesActive", "dev")
            // seed4j-needle-gradle-properties
            """
          )
          .doesNotContain(
            """
            extra.set("springProfilesActive", "local")\
            """
          );
      }

      @Test
      void shouldNotUpdateExistingProfilePropertyWithSameValue() {
        Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile-and-properties");
        GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
          Indentation.DEFAULT,
          projectFolder,
          emptyModuleContext(),
          files,
          fileReplacer
        );
        gradleCommandHandler.handle(new SetBuildProperty(springProfilesActiveProperty(), localBuildProfile()));

        gradleCommandHandler.handle(new SetBuildProperty(springProfilesActiveProperty(), localBuildProfile()));

        assertThat(scriptPluginContent(projectFolder, localBuildProfile())).contains(
          """
          extra.set("springProfilesActive", "local")
          // seed4j-needle-gradle-properties
          """
        );
      }
    }
  }

  @Nested
  class HandleAddJavaBuildProfile {

    @Test
    void shouldEnablePrecompiledScriptPluginsToBuildGradleFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddJavaBuildProfile(buildProfileId("local"))
      );

      assertFileExists(projectFolder, "buildSrc/build.gradle.kts", "The file build.gradle.kts should exist at %s");
    }

    @Test
    void shouldInjectTomlVersionCatalogLibsIntoBuildGradleFileWithProfiles() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddJavaBuildProfile(buildProfileId("local"))
      );

      assertFileExists(projectFolder, "buildSrc/settings.gradle.kts", "The file settings.gradle.kts should exist at %s");
    }

    @Test
    void shouldAddProfileWithIdOnlyToBuildGradleFileWithoutProfiles() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddJavaBuildProfile(buildProfileId("local"))
      );

      assertThat(buildGradleContent(projectFolder)).contains(
        """
        if (profiles.contains("local")) {
          apply(plugin = "profile-local")
        }
        // seed4j-needle-profile-activation\
        """
      );
      assertFileExists(
        projectFolder,
        "buildSrc/src/main/kotlin/profile-local.gradle.kts",
        "The file profile-local.gradle.kts should exist at %s"
      );
    }

    @Test
    void shouldAddProfileWithIdOnlyToBuildGradleFileWithProfiles() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        projectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );

      gradleCommandHandler.handle(new AddJavaBuildProfile(buildProfileId("local")));
      gradleCommandHandler.handle(new AddJavaBuildProfile(buildProfileId("dev")));

      assertThat(buildGradleContent(projectFolder)).contains(
        """
        if (profiles.contains("local")) {
          apply(plugin = "profile-local")
        }
        if (profiles.contains("dev")) {
          apply(plugin = "profile-dev")
        }
        // seed4j-needle-profile-activation\
        """
      );
      assertFileExists(
        projectFolder,
        "buildSrc/src/main/kotlin/profile-local.gradle.kts",
        "The file profile-local.gradle.kts should exist at %s"
      );
    }

    @Test
    void shouldNotDuplicateExistingProfile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        projectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );

      gradleCommandHandler.handle(new AddJavaBuildProfile(buildProfileId("local")));
      gradleCommandHandler.handle(new AddJavaBuildProfile(buildProfileId("local")));

      assertThat(buildGradleContent(projectFolder)).contains(
        """
        val profiles = (project.findProperty("profiles") as String? ?: "")
          .split(",")
          .map { it.trim() }
          .filter { it.isNotEmpty() }
        if (profiles.contains("local")) {
          apply(plugin = "profile-local")
        }
        // seed4j-needle-profile-activation\
        """
      );
      assertFileExists(
        projectFolder,
        "buildSrc/src/main/kotlin/profile-local.gradle.kts",
        "The file profile-local.gradle.kts should exist at %s"
      );
    }

    @ParameterizedTest
    @MethodSource("provideBuildProfileActivations")
    void shouldNotAddDefaultActivationToBuildGradleFile(BuildProfileActivation profileActivation) {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddJavaBuildProfile(buildProfileId("local"), profileActivation)
      );

      assertThat(buildGradleContent(projectFolder)).contains(
        """
        if (profiles.contains("local")) {
          apply(plugin = "profile-local")
        }
        // seed4j-needle-profile-activation\
        """
      );
    }

    private static Stream<BuildProfileActivation> provideBuildProfileActivations() {
      return Stream.of(BuildProfileActivation.builder().build(), BuildProfileActivation.builder().activeByDefault(false).build());
    }

    @Test
    void shouldAddDefaultActivationWithActivationByDefaultTrueToBuildGradleFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddJavaBuildProfile(buildProfileId("local"), BuildProfileActivation.builder().activeByDefault().build())
      );

      assertThat(buildGradleContent(projectFolder)).contains(
        """
        if (profiles.isEmpty() || profiles.contains("local")) {
          apply(plugin = "profile-local")
        }
        // seed4j-needle-profile-activation\
        """
      );
    }

    @Test
    void shouldNotDuplicateExistingProfileWithDifferentActivation() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        projectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );

      gradleCommandHandler.handle(
        new AddJavaBuildProfile(buildProfileId("local"), BuildProfileActivation.builder().activeByDefault(false).build())
      );
      gradleCommandHandler.handle(
        new AddJavaBuildProfile(buildProfileId("local"), BuildProfileActivation.builder().activeByDefault(true).build())
      );

      assertThat(buildGradleContent(projectFolder)).contains(
        """
        val profiles = (project.findProperty("profiles") as String? ?: "")
          .split(",")
          .map { it.trim() }
          .filter { it.isNotEmpty() }
        if (profiles.contains("local")) {
          apply(plugin = "profile-local")
        }
        // seed4j-needle-profile-activation\
        """
      );
      assertFileExists(
        projectFolder,
        "buildSrc/src/main/kotlin/profile-local.gradle.kts",
        "The file profile-local.gradle.kts should exist at %s"
      );
    }
  }

  @Nested
  class HandleAddAnnotationProcessor {

    private final Seed4JProjectFolder emptyGradleProjectFolder = projectFrom("src/test/resources/projects/empty-gradle");

    @Test
    void shouldAddAnnotationProcessorInBuildGradleFile() {
      JavaAnnotationProcessor dependency = javaAnnotationProcessor()
        .groupId("com.google.auto.service")
        .artifactId("auto-service")
        .versionSlug("auto-service")
        .build();
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddJavaAnnotationProcessor(dependency)
      );

      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains("annotationProcessor(libs.auto.service)");
      assertThat(versionCatalogContent(emptyGradleProjectFolder)).contains(
        """
        [libraries]
        auto-service = { module = "com.google.auto.service:auto-service", version.ref = "auto-service" }
        """
      );
    }

    @Test
    void shouldNotDuplicateAnnotationProcessorInBuildGradleFile() {
      JavaAnnotationProcessor dependency = javaAnnotationProcessor()
        .groupId("com.google.auto.service")
        .artifactId("auto-service")
        .versionSlug("auto-service")
        .build();
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      AddJavaAnnotationProcessor command = new AddJavaAnnotationProcessor(dependency);
      gradleCommandHandler.handle(command);
      gradleCommandHandler.handle(command);

      assertThat(buildGradleContent(emptyGradleProjectFolder)).containsOnlyOnce("annotationProcessor(libs.auto.service)");
    }

    @Test
    void shouldReuseExistingLibraryAliasForSameCoordinates() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(
        new AddDirectJavaDependency(
          javaDependency()
            .groupId("org.springframework.boot")
            .artifactId("spring-boot-starter")
            .versionSlug("spring-boot")
            .dependencySlug("boot-starter")
            .build()
        )
      );

      gradleCommandHandler.handle(addSpringBootStarterAnnotationProcessor());

      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains("annotationProcessor(libs.boot.starter)");
      assertThat(versionCatalogContent(emptyGradleProjectFolder))
        .doesNotContain("spring-boot-starter = {")
        .contains("boot-starter = { module = \"org.springframework.boot:spring-boot-starter\", version.ref = \"spring-boot\" }");
    }

    @Test
    void shouldReuseExistingLibraryAliasDeclaredWithGroupAndName() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-legacy-catalog");

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        addSpringBootStarterAnnotationProcessor()
      );

      assertThat(buildGradleContent(projectFolder)).contains("annotationProcessor(libs.boot.starter)");
      assertThat(versionCatalogContent(projectFolder))
        .doesNotContain("spring-boot-starter = {")
        .contains("boot-starter = { name = \"spring-boot-starter\", group = \"org.springframework.boot\", version.ref = \"spring-boot\" }");
    }
  }

  @Nested
  class HandleAddDirectJavaDependency {

    private final Seed4JProjectFolder emptyGradleProjectFolder = projectFrom("src/test/resources/projects/empty-gradle");

    @Test
    void shouldAddEntryInLibrariesSectionToExistingTomlVersionCatalog() {
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddDirectJavaDependency(springBootStarterWebDependency())
      );

      assertThat(versionCatalogContent(emptyGradleProjectFolder)).contains(
        """
        spring-boot-starter-webmvc = { module = "org.springframework.boot:spring-boot-starter-webmvc" }
        """
      );
    }

    @Test
    void shouldUpdateEntryInLibrariesSectionToExistingTomlVersionCatalog() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      JavaDependency initialDependency = javaDependency()
        .groupId("org.springframework.boot")
        .artifactId("spring-boot-starter-webmvc")
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(initialDependency));

      JavaDependency updatedDependency = javaDependency().groupId("org.spring.boot").artifactId("spring-boot-starter-webmvc").build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(updatedDependency));

      assertThat(versionCatalogContent(emptyGradleProjectFolder)).contains(
        """
        spring-boot-starter-webmvc = { module = "org.spring.boot:spring-boot-starter-webmvc" }
        """
      );
    }

    @Test
    void shouldIncludeVersionRefInLibrariesSectionOfTomlVersionCatalog() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );

      JavaDependency dependency = javaDependency()
        .groupId("org.spring.boot")
        .artifactId("spring-boot-starter-webmvc")
        .versionSlug("spring-boot")
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependency));

      assertThat(versionCatalogContent(emptyGradleProjectFolder)).contains(
        """
        spring-boot-starter-webmvc = { module = "org.spring.boot:spring-boot-starter-webmvc", version.ref = "spring-boot" }
        """
      );
    }

    @Test
    void shouldUseValidLibraryAlias() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );

      JavaDependency dependency = javaDependency().groupId("com.zaxxer").artifactId("HikariCP").build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependency));

      assertThat(versionCatalogContent(emptyGradleProjectFolder)).contains(
        """
        hikariCP = { module = "com.zaxxer:HikariCP" }
        """
      );
      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains("implementation(libs.hikariCP)");
    }

    @EnumSource(value = JavaDependencyScope.class, mode = EXCLUDE, names = { "TEST", "RUNTIME", "PROVIDED", "IMPORT" })
    @ParameterizedTest
    void shouldAddImplementationDependencyInBuildGradleFileForScope(JavaDependencyScope scope) {
      JavaDependency dependency = javaDependency().groupId("org.spring.boot").artifactId("spring-boot-starter-webmvc").scope(scope).build();
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddDirectJavaDependency(dependency)
      );

      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains("implementation(libs.spring.boot.starter.webmvc)");
    }

    @Test
    void shouldAddRuntimeOnlyDependencyInBuildGradleFileForRuntimeScope() {
      JavaDependency dependency = javaDependency()
        .groupId("org.spring.boot")
        .artifactId("spring-boot-starter-webmvc")
        .scope(JavaDependencyScope.RUNTIME)
        .build();
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddDirectJavaDependency(dependency)
      );

      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains("runtimeOnly(libs.spring.boot.starter.webmvc)");
    }

    @Test
    void shouldAddCompileOnlyDependencyInBuildGradleFileForProvidedScope() {
      JavaDependency dependency = javaDependency()
        .groupId("org.spring.boot")
        .artifactId("spring-boot-starter-webmvc")
        .scope(JavaDependencyScope.PROVIDED)
        .build();
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddDirectJavaDependency(dependency)
      );

      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains("compileOnly(libs.spring.boot.starter.webmvc)");
    }

    @Test
    void shouldAddTestImplementationDependencyInBuildGradleFileForTestScope() {
      JavaDependency dependency = javaDependency()
        .groupId("org.junit.jupiter")
        .artifactId("junit-jupiter-engine")
        .scope(JavaDependencyScope.TEST)
        .build();
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddDirectJavaDependency(dependency)
      );

      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains("testImplementation(libs.junit.jupiter.engine)");
    }

    @Test
    void shouldAddDependencyExclusionsInBuildGradleFile() {
      JavaDependency dependency = javaDependency()
        .groupId("org.springframework.boot")
        .artifactId("spring-boot-starter-webmvc")
        .addExclusion(groupId("org.springframework.boot"), artifactId("spring-boot-starter-tomcat"))
        .addExclusion(groupId("org.springframework.boot"), artifactId("spring-boot-starter-json"))
        .build();
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddDirectJavaDependency(dependency)
      );

      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains(
        """
          implementation(libs.spring.boot.starter.webmvc) {
            exclude(group = "org.springframework.boot", module = "spring-boot-starter-tomcat")
            exclude(group = "org.springframework.boot", module = "spring-boot-starter-json")
          }
        """
      );
    }

    @Test
    void shouldAddDependencyWithClassifierInBuildGradleFile() {
      JavaDependency dependency = javaDependency()
        .groupId("com.seed4j")
        .artifactId("seed4j")
        .classifier("tests")
        .scope(JavaDependencyScope.TEST)
        .build();
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddDirectJavaDependency(dependency)
      );

      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains(
        "testImplementation(variantOf(libs.seed4j) { classifier(\"tests\") })"
      );
    }

    @Test
    void shouldAddDependencyWithClassifierAndExclusionsInBuildGradleFile() {
      JavaDependency dependency = javaDependency()
        .groupId("com.seed4j")
        .artifactId("seed4j")
        .classifier("tests")
        .scope(JavaDependencyScope.TEST)
        .addExclusion(groupId("org.springframework.boot"), artifactId("spring-boot-starter-tomcat"))
        .build();
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddDirectJavaDependency(dependency)
      );

      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains(
        """
          testImplementation(variantOf(libs.seed4j) { classifier("tests") }) {
            exclude(group = "org.springframework.boot", module = "spring-boot-starter-tomcat")
          }
        """
      );
    }

    @Test
    void shouldAddDependenciesInOrder() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );

      JavaDependency dependencyCompile = javaDependency()
        .groupId("org.junit.jupiter")
        .artifactId("junit-jupiter-engine")
        .scope(JavaDependencyScope.PROVIDED)
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependencyCompile));

      JavaDependency dependencyRuntime = javaDependency()
        .groupId("org.springframework.boot")
        .artifactId("spring-boot-starter-webmvc")
        .scope(JavaDependencyScope.RUNTIME)
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependencyRuntime));

      JavaDependency dependencyTestImplementation = javaDependency()
        .groupId("org.junit.jupiter")
        .artifactId("junit-jupiter-engine")
        .scope(JavaDependencyScope.TEST)
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependencyTestImplementation));

      JavaDependency dependencyImplementation = javaDependency().groupId("com.google.guava").artifactId("guava").build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependencyImplementation));

      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains(
        """
        dependencies {
          implementation(libs.guava)
          // seed4j-needle-gradle-implementation-dependencies
          compileOnly(libs.junit.jupiter.engine)
          // seed4j-needle-gradle-compile-dependencies
          // seed4j-needle-gradle-annotation-processors
          runtimeOnly(libs.spring.boot.starter.webmvc)
          // seed4j-needle-gradle-runtime-dependencies
          testImplementation(libs.junit.jupiter.engine)
          // seed4j-needle-gradle-test-dependencies
        }
        """
      );
    }

    @Test
    void shouldAddDependencyToBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");
      JavaDependency dependency = javaDependency()
        .groupId("org.spring.boot")
        .artifactId("spring-boot-starter-webmvc")
        .scope(JavaDependencyScope.RUNTIME)
        .build();

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddDirectJavaDependency(dependency, localBuildProfile())
      );

      assertThat(scriptPluginContent(projectFolder, localBuildProfile())).contains(
        """
        runtimeOnly(libs.findLibrary("spring.boot.starter.webmvc").get())\
        """
      );
    }
  }

  @Nested
  class HandleRemoveAnnotationProcessor {

    private final Seed4JProjectFolder emptyGradleProjectFolder = projectFrom("src/test/resources/projects/empty-gradle");

    @Test
    void shouldRemoveEntryInLibrariesSection() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(
        new AddJavaAnnotationProcessor(
          javaAnnotationProcessor().groupId("org.springframework.boot").artifactId("spring-boot-starter").build()
        )
      );

      gradleCommandHandler.handle(new RemoveJavaAnnotationProcessor(defaultVersionDependency().id()));

      assertThat(versionCatalogContent(emptyGradleProjectFolder))
        .doesNotContain("spring-boot-starter = {")
        .doesNotContain("module = \"org.springframework.boot:spring-boot-starter\"");
    }

    @Test
    void shouldRemoveDependencyInBuildGradleFile() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(
        new AddJavaAnnotationProcessor(
          javaAnnotationProcessor().groupId("org.springframework.boot").artifactId("spring-boot-starter").build()
        )
      );

      gradleCommandHandler.handle(new RemoveJavaAnnotationProcessor(defaultVersionDependency().id()));

      assertThat(buildGradleContent(emptyGradleProjectFolder)).doesNotContain("annotationProcessor(libs.spring.boot.starter)");
    }

    @Test
    void shouldKeepDirectDependencyWithSameCoordinates() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new AddDirectJavaDependency(defaultVersionDependency()));
      gradleCommandHandler.handle(addSpringBootStarterAnnotationProcessor());

      gradleCommandHandler.handle(new RemoveJavaAnnotationProcessor(defaultVersionDependency().id()));

      assertThat(buildGradleContent(emptyGradleProjectFolder))
        .contains("implementation(libs.spring.boot.starter)")
        .doesNotContain("annotationProcessor(libs.spring.boot.starter)");
      assertThat(versionCatalogContent(emptyGradleProjectFolder)).contains("spring-boot-starter = {");
    }
  }

  @Nested
  class HandleRemoveDirectJavaDependency {

    private final Seed4JProjectFolder emptyGradleProjectFolder = projectFrom("src/test/resources/projects/empty-gradle");

    @Test
    void shouldRemoveEntryInLibrariesSection() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new AddDirectJavaDependency(defaultVersionDependency()));

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(defaultVersionDependency().id()));

      assertThat(versionCatalogContent(emptyGradleProjectFolder))
        .doesNotContain("spring-boot-starter = {")
        .doesNotContain("module = \"org.springframework.boot:spring-boot-starter\"");
    }

    @Test
    void shouldRemoveEntryInLibrariesSectionAndEntryInVersionsSection() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new SetVersion(jsonWebTokenVersion()));
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependencyWithVersion()));

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(dependencyWithVersion().id()));

      assertThat(versionCatalogContent(emptyGradleProjectFolder))
        .doesNotContain("json-web-token = ")
        .doesNotContain("jjwt-jackson = {")
        .doesNotContain("module = \"io.jsonwebtoken:jjwt-jackson\"")
        .doesNotContain("ref = \"json-web-token\"");
    }

    @Test
    void shouldRemoveEntryInLibrariesSectionButKeepEntryInVersionsSectionIfStillUsedByAnotherDependency() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new SetVersion(springBootVersion()));
      JavaDependency starterWebDependency = javaDependency()
        .groupId("org.springframework.boot")
        .artifactId("spring-boot-starter-webmvc")
        .versionSlug("spring-boot")
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(starterWebDependency));
      gradleCommandHandler.handle(
        new AddDirectJavaDependency(
          javaDependency().groupId("org.springframework.boot").artifactId("spring-boot-starter-data-jpa").versionSlug("spring-boot").build()
        )
      );

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(starterWebDependency.id()));

      assertThat(versionCatalogContent(emptyGradleProjectFolder))
        .contains("spring-boot = ")
        .doesNotContain("spring-boot-starter-webmvc = {")
        .contains("spring-boot-starter-data-jpa = {");
    }

    @Test
    void shouldRemoveDependencyInBuildGradleFile() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new AddDirectJavaDependency(defaultVersionDependency()));

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(defaultVersionDependency().id()));

      assertThat(buildGradleContent(emptyGradleProjectFolder)).doesNotContain("implementation(libs.spring.boot.starter)");
    }

    @Test
    void shouldRemoveDependencyWithExclusionInBuildGradleFile() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependencyWithVersionAndExclusion()));

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(dependencyWithVersionAndExclusion().id()));

      assertThat(buildGradleContent(emptyGradleProjectFolder)).doesNotContain("implementation(libs.jjwt.jackson)");
    }

    @Test
    void shouldRemoveDependencyWithClassifierInBuildGradleFile() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      JavaDependency dependency = javaDependency()
        .groupId("com.seed4j")
        .artifactId("seed4j")
        .classifier("tests")
        .scope(JavaDependencyScope.TEST)
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependency));

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(dependency.id()));

      assertThat(buildGradleContent(emptyGradleProjectFolder)).doesNotContain("testImplementation(variantOf(libs.seed4j)");
    }

    @Test
    void shouldRemoveDependencyWithClassifierAndExclusionInBuildGradleFile() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      JavaDependency dependency = javaDependency()
        .groupId("com.seed4j")
        .artifactId("seed4j")
        .classifier("tests")
        .scope(JavaDependencyScope.TEST)
        .addExclusion(groupId("org.springframework.boot"), artifactId("spring-boot-starter-tomcat"))
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependency));

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(dependency.id()));

      assertThat(buildGradleContent(emptyGradleProjectFolder)).doesNotContain("testImplementation(variantOf(libs.seed4j)");
    }

    @Test
    void shouldRemoveTestDependencyInBuildGradleFile() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      JavaDependency dependency = javaDependency()
        .groupId("org.junit.jupiter")
        .artifactId("junit-jupiter-engine")
        .scope(JavaDependencyScope.TEST)
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependency));

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(dependency.id()));

      assertThat(buildGradleContent(emptyGradleProjectFolder)).doesNotContain("testImplementation(libs.junit.jupiter.engine)");
    }

    @Test
    void shouldRemoveRuntimeDependencyInBuildGradleFile() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      JavaDependency dependency = javaDependency()
        .groupId("org.junit.jupiter")
        .artifactId("junit-jupiter-engine")
        .scope(JavaDependencyScope.RUNTIME)
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependency));

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(dependency.id()));

      assertThat(buildGradleContent(emptyGradleProjectFolder)).doesNotContain("runtimeOnly(libs.junit.jupiter.engine)");
    }

    @Test
    void shouldRemoveProvidedDependencyInBuildGradleFile() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      JavaDependency dependency = javaDependency()
        .groupId("org.junit.jupiter")
        .artifactId("junit-jupiter-engine")
        .scope(JavaDependencyScope.PROVIDED)
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependency));

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(dependency.id()));

      assertThat(buildGradleContent(emptyGradleProjectFolder)).doesNotContain("compileOnly(libs.junit.jupiter.engine)");
    }

    @Test
    void shouldRemoveRuntimeDependencyInBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        projectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      JavaDependency dependency = javaDependency()
        .groupId("org.junit.jupiter")
        .artifactId("junit-jupiter-engine")
        .scope(JavaDependencyScope.RUNTIME)
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependency, localBuildProfile()));

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(dependency.id(), localBuildProfile()));

      assertThat(scriptPluginContent(projectFolder, localBuildProfile())).doesNotContain(
        """
        runtimeOnly(libs.findLibrary("junit.jupiter.engine").get())
        """
      );
    }

    @Test
    void shouldNotRemoveEntryInLibrariesSectionWhenDependencyNotFoundInBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        projectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      JavaDependency dependency = javaDependency()
        .groupId("org.junit.jupiter")
        .artifactId("junit-jupiter-engine")
        .scope(JavaDependencyScope.RUNTIME)
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependency));

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(dependency.id(), localBuildProfile()));

      assertThat(versionCatalogContent(projectFolder))
        .contains("junit-jupiter-engine = {")
        .contains("module = \"org.junit.jupiter:junit-jupiter-engine\"");
    }

    @Test
    void shouldRemoveEntryInLibrariesSectionAndEntryInVersionsSectionWhenRemovedDependencyIsInBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        projectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new SetVersion(jsonWebTokenVersion()));
      gradleCommandHandler.handle(new AddDirectJavaDependency(dependencyWithVersion(), localBuildProfile()));

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(dependencyWithVersion().id(), localBuildProfile()));

      assertThat(versionCatalogContent(projectFolder))
        .doesNotContain("json-web-token = ")
        .doesNotContain("jjwt-jackson = {")
        .doesNotContain("module = \"io.jsonwebtoken:jjwt-jackson\"")
        .doesNotContain("ref = \"json-web-token\"");
    }

    @Test
    void shouldRemoveEntryInLibrariesSectionButKeepEntryInVersionsSectionIfStillUsedByDependencyInBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        projectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new SetVersion(springBootVersion()));
      JavaDependency starterWebDependency = javaDependency()
        .groupId("org.springframework.boot")
        .artifactId("spring-boot-starter-webmvc")
        .versionSlug("spring-boot")
        .build();
      gradleCommandHandler.handle(new AddDirectJavaDependency(starterWebDependency));
      gradleCommandHandler.handle(
        new AddDirectJavaDependency(
          javaDependency()
            .groupId("org.springframework.boot")
            .artifactId("spring-boot-starter-data-jpa")
            .versionSlug("spring-boot")
            .build(),
          localBuildProfile()
        )
      );

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(starterWebDependency.id()));

      assertThat(versionCatalogContent(projectFolder))
        .contains("spring-boot = ")
        .doesNotContain("spring-boot-starter-webmvc = {")
        .contains("spring-boot-starter-data-jpa = {");
    }

    @Test
    void shouldKeepAnnotationProcessorWithSameCoordinates() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new AddDirectJavaDependency(defaultVersionDependency()));
      gradleCommandHandler.handle(addSpringBootStarterAnnotationProcessor());

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(defaultVersionDependency().id()));

      assertThat(buildGradleContent(emptyGradleProjectFolder))
        .contains("annotationProcessor(libs.spring.boot.starter)")
        .doesNotContain("implementation(libs.spring.boot.starter)");
      assertThat(versionCatalogContent(emptyGradleProjectFolder)).contains("spring-boot-starter = {");
    }
  }

  @Nested
  class HandleAddJavaDependencyManagement {

    private final Seed4JProjectFolder emptyGradleProjectFolder = projectFrom("src/test/resources/projects/empty-gradle");

    @Test
    void shouldAddEntryInLibrariesSectionToExistingTomlVersionCatalog() {
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddJavaDependencyManagement(springBootDependencyManagement())
      );

      assertThat(versionCatalogContent(emptyGradleProjectFolder)).contains(
        """
        spring-boot-dependencies = { module = "org.springframework.boot:spring-boot-dependencies", version.ref = "spring-boot" }
        """
      );
    }

    @Test
    void shouldAddImplementationDependencyInBuildGradleFileForScope() {
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddJavaDependencyManagement(springBootDependencyManagement())
      );

      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains("implementation(platform(libs.spring.boot.dependencies))");
    }

    @Test
    void shouldAddDependencyExclusionsInBuildGradleFile() {
      JavaDependency dependency = javaDependency()
        .groupId("org.springframework.boot")
        .artifactId("spring-boot-starter-webmvc")
        .scope(JavaDependencyScope.IMPORT)
        .addExclusion(groupId("org.springframework.boot"), artifactId("spring-boot-starter-tomcat"))
        .addExclusion(groupId("org.springframework.boot"), artifactId("spring-boot-starter-json"))
        .build();
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddJavaDependencyManagement(dependency)
      );

      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains(
        """
          implementation(platform(libs.spring.boot.starter.webmvc)) {
            exclude(group = "org.springframework.boot", module = "spring-boot-starter-tomcat")
            exclude(group = "org.springframework.boot", module = "spring-boot-starter-json")
          }
        """
      );
    }

    @Test
    void shouldAddImplementationDependencyInBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        new AddJavaDependencyManagement(springBootDependencyManagement(), localBuildProfile())
      );

      assertThat(scriptPluginContent(projectFolder, localBuildProfile())).contains(
        """
        implementation(platform(libs.findLibrary("spring.boot.dependencies").get()))\
        """
      );
    }
  }

  @Nested
  class HandleRemoveJavaDependencyManagement {

    private final Seed4JProjectFolder emptyGradleProjectFolder = projectFrom("src/test/resources/projects/empty-gradle");

    @Test
    void shouldRemoveEntryInLibrariesSection() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new AddJavaDependencyManagement(springBootDependencyManagement()));

      gradleCommandHandler.handle(new RemoveJavaDependencyManagement(springBootDependencyManagement().id()));

      assertThat(versionCatalogContent(emptyGradleProjectFolder))
        .doesNotContain("spring-boot-dependencies = {")
        .doesNotContain("module = \"org.springframework.boot:spring-boot-dependencies\"");
    }

    @Test
    void shouldRemoveEntryInLibrariesSectionAndEntryInVersionsSection() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new SetVersion(springBootVersion()));
      gradleCommandHandler.handle(new AddJavaDependencyManagement(springBootDependencyManagement()));

      gradleCommandHandler.handle(new RemoveJavaDependencyManagement(springBootDependencyManagement().id()));

      assertThat(versionCatalogContent(emptyGradleProjectFolder))
        .doesNotContain("spring-boot = ")
        .doesNotContain("spring-boot-dependencies = {")
        .doesNotContain("module = \"org.springframework.boot:spring-boot-dependencies\"");
    }

    @Test
    void shouldRemoveEntryInLibrariesSectionButKeepEntryInVersionsSectionIfStillUsedByAnotherDependencyManagement() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new SetVersion(springBootVersion()));
      gradleCommandHandler.handle(new AddJavaDependencyManagement(springBootDependencyManagement()));
      gradleCommandHandler.handle(
        new AddJavaDependencyManagement(
          javaDependency()
            .groupId("org.springframework.boot")
            .artifactId("spring-boot-starter-data-jpa")
            .versionSlug("spring-boot")
            .scope(JavaDependencyScope.IMPORT)
            .build()
        )
      );

      gradleCommandHandler.handle(new RemoveJavaDependencyManagement(springBootDependencyManagement().id()));

      assertThat(versionCatalogContent(emptyGradleProjectFolder))
        .contains("spring-boot = ")
        .doesNotContain("spring-boot-dependencies = {")
        .contains("spring-boot-starter-data-jpa = {");
    }

    @Test
    void shouldRemoveDependencyInBuildGradleFile() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new AddJavaDependencyManagement(springBootDependencyManagement()));

      gradleCommandHandler.handle(new RemoveJavaDependencyManagement(springBootDependencyManagement().id()));

      assertThat(buildGradleContent(emptyGradleProjectFolder)).doesNotContain("implementation(platform(libs.spring.boot.dependencies))");
    }

    @Test
    void shouldRemoveDependencyWithExclusionInBuildGradleFile() {
      var dependency = javaDependency()
        .groupId("org.springframework.boot")
        .artifactId("spring-boot-dependencies")
        .addExclusion(jsonWebTokenDependencyId())
        .addExclusion(springBootDependencyId())
        .scope(JavaDependencyScope.IMPORT)
        .type(JavaDependencyType.POM)
        .build();
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new AddJavaDependencyManagement(dependency));
      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains("implementation(platform(libs.spring.boot.dependencies))");

      gradleCommandHandler.handle(new RemoveDirectJavaDependency(dependency.id()));

      assertThat(buildGradleContent(emptyGradleProjectFolder)).doesNotContain("implementation(platform(libs.spring.boot.dependencies))");
    }

    @Test
    void shouldRemoveDependencyInBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        projectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new AddJavaDependencyManagement(springBootDependencyManagement(), localBuildProfile()));

      gradleCommandHandler.handle(new RemoveJavaDependencyManagement(springBootDependencyManagement().id(), localBuildProfile()));

      assertThat(buildGradleContent(projectFolder)).doesNotContain(
        """
        implementation(platform(libs.findLibrary("spring.boot.dependencies").get()))\
        """
      );
    }

    @Test
    void shouldNotRemoveEntryInLibrariesSectionWhenDependencyManagerNotFoundInBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        projectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new AddJavaDependencyManagement(springBootDependencyManagement()));

      gradleCommandHandler.handle(new RemoveJavaDependencyManagement(springBootDependencyManagement().id(), localBuildProfile()));

      assertThat(versionCatalogContent(projectFolder))
        .contains("spring-boot-dependencies = {")
        .contains("module = \"org.springframework.boot:spring-boot-dependencies\"");
    }

    @Test
    void shouldRemoveEntryInLibrariesSectionAndEntryInVersionsSectionWhenRemovedDependencyManagementIsInBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        projectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new SetVersion(springBootVersion()));
      gradleCommandHandler.handle(new AddJavaDependencyManagement(springBootDependencyManagement(), localBuildProfile()));

      gradleCommandHandler.handle(new RemoveJavaDependencyManagement(springBootDependencyManagement().id(), localBuildProfile()));

      assertThat(versionCatalogContent(projectFolder))
        .doesNotContain("spring-boot = ")
        .doesNotContain("spring-boot-dependencies = {")
        .doesNotContain("module = \"org.springframework.boot:spring-boot-dependencies\"");
    }

    @Test
    void shouldRemoveEntryInLibrariesSectionButKeepEntryInVersionsSectionIfStillUsedByDependencyManagementInBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        projectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      gradleCommandHandler.handle(new SetVersion(springBootVersion()));
      gradleCommandHandler.handle(new AddJavaDependencyManagement(springBootDependencyManagement()));
      gradleCommandHandler.handle(
        new AddJavaDependencyManagement(
          javaDependency()
            .groupId("org.springframework.boot")
            .artifactId("spring-boot-starter-data-jpa")
            .versionSlug("spring-boot")
            .scope(JavaDependencyScope.IMPORT)
            .build(),
          localBuildProfile()
        )
      );

      gradleCommandHandler.handle(new RemoveJavaDependencyManagement(springBootDependencyManagement().id()));

      assertThat(versionCatalogContent(projectFolder))
        .contains("spring-boot = ")
        .doesNotContain("spring-boot-dependencies = {")
        .contains("spring-boot-starter-data-jpa = {");
    }
  }

  @Nested
  class HandleAddGradlePlugin {

    private final Seed4JProjectFolder emptyGradleProjectFolder = projectFrom("src/test/resources/projects/empty-gradle");

    @Test
    void shouldDeclareAndConfigureCorePluginAndAddImportInBuildGradleFile() {
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        AddGradlePlugin.builder().plugin(checkstyleGradlePlugin()).build()
      );

      assertThat(buildGradleContent(emptyGradleProjectFolder))
        .contains(
          """
          import java.util.Properties
          // seed4j-needle-gradle-imports
          """
        )
        .contains(
          """
          plugins {
            java
            checkstyle
            // seed4j-needle-gradle-plugins
          }
          """
        )
        .contains(
          """

          checkstyle {
            toolVersion = libs.versions.checkstyle.get()
          }

          // seed4j-needle-gradle-plugins-configurations
          """
        );
    }

    @Test
    void shouldDeclareAndConfigureCommunityPluginAndAddImportInBuildGradleFile() {
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(
        AddGradlePlugin.builder().plugin(nodeGradlePlugin()).build()
      );

      assertThat(buildGradleContent(emptyGradleProjectFolder))
        .contains(
          """
          import com.github.gradle.node.npm.task.NpmTask
          // seed4j-needle-gradle-imports
          """
        )
        .contains(
          """
          plugins {
            java
            alias(libs.plugins.node.gradle)
            // seed4j-needle-gradle-plugins
          }
          """
        )
        .contains(
          """
          node {
            version.set("v20.14.0")
            npmVersion.set("10.8.1")
            npmWorkDir.set(file("build"))
          }

          val buildTaskUsingNpm = tasks.register<NpmTask>("buildNpm") {
            description = "Build the frontend project using NPM"
            group = "Build"
            dependsOn("npmInstall")
            npmCommand.set(listOf("run", "build"))
            environment.set(mapOf("APP_VERSION" to project.version.toString()))
          }

          val testTaskUsingNpm = tasks.register<NpmTask>("testNpm") {
            description = "Test the frontend project using NPM"
            group = "verification"
            dependsOn("npmInstall", "buildNpm")
            npmCommand.set(listOf("run", "test"))
            ignoreExitValue.set(false)
            workingDir.set(projectDir)
            execOverrides {
              standardOutput = System.out
            }
          }

          tasks.bootJar {
            dependsOn("buildNpm")
            from("build/classes/static") {
                into("BOOT-INF/classes/static")
            }
          }
          """
        );
    }

    @Test
    void shouldApplyVersionCatalogReferenceConvention() {
      GradlePlugin plugin = gradleCommunityPlugin().id("org.springframework.boot").pluginSlug("spring-boot").build();
      AddGradlePlugin build = AddGradlePlugin.builder().plugin(plugin).build();
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(build);

      assertThat(versionCatalogContent(emptyGradleProjectFolder)).contains("spring-boot = {");
      // "-" is transformed to "." in the plugin slug
      assertThat(buildGradleContent(emptyGradleProjectFolder)).contains("alias(libs.plugins.spring.boot)");
    }

    @Test
    void shouldAddToolVersion() {
      AddGradlePlugin build = AddGradlePlugin.builder().plugin(checkstyleGradlePlugin()).toolVersion(checkstyleToolVersion()).build();
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(build);

      assertThat(versionCatalogContent(emptyGradleProjectFolder)).contains(
        """
        checkstyle = "8.42.1"
        """
      );
    }

    @Test
    void shouldAddPluginVersion() {
      AddGradlePlugin build = AddGradlePlugin.builder().plugin(checkstyleGradlePlugin()).pluginVersion(checkstyleToolVersion()).build();
      new GradleCommandHandler(Indentation.DEFAULT, emptyGradleProjectFolder, emptyModuleContext(), files, fileReplacer).handle(build);

      assertThat(versionCatalogContent(emptyGradleProjectFolder)).contains(
        """
        checkstyle = "8.42.1"
        """
      );
    }

    @Test
    void shouldIgnoreAlreadyDeclaredPluginInBuildGradleFile() {
      GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
        Indentation.DEFAULT,
        emptyGradleProjectFolder,
        emptyModuleContext(),
        files,
        fileReplacer
      );
      AddGradlePlugin command = AddGradlePlugin.builder().plugin(checkstyleGradlePlugin()).build();
      gradleCommandHandler.handle(command);

      gradleCommandHandler.handle(command);

      assertThat(buildGradleContent(emptyGradleProjectFolder))
        .containsOnlyOnce(
          """
          import java.util.Properties
          """
        )
        .contains(
          """
          plugins {
            java
            checkstyle
            // seed4j-needle-gradle-plugins
          }
          """
        )
        .contains(
          """
          java {
            toolchain {
              languageVersion = JavaLanguageVersion.of(25)
            }
          }

          checkstyle {
            toolVersion = libs.versions.checkstyle.get()
          }

          // seed4j-needle-gradle-plugins-configurations
          """
        );
    }

    @Test
    void shouldDeclareAndConfigureCommunityPluginInBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        AddGradlePlugin.builder().plugin(gitPropertiesGradleProfilePlugin()).buildProfile(localBuildProfile()).build()
      );

      assertThat(versionCatalogContent(projectFolder)).contains(
        """
        gradle-git-properties = { module = "com.gorylenko.gradle-git-properties:gradle-git-properties", version.ref = "git-properties" }
        """
      );
      assertThat(pluginBuildGradleContent(projectFolder)).contains("implementation(libs.gradle.git.properties)");
      assertThat(scriptPluginContent(projectFolder, localBuildProfile()))
        .contains(
          """
          plugins {
            java
            id("com.gorylenko.gradle-git-properties")
            // seed4j-needle-gradle-plugins
          }
          """
        )
        .contains(
          """

          gitProperties {
            failOnNoGitDirectory = false
            keys = listOf("git.branch", "git.commit.id.abbrev", "git.commit.id.describe", "git.build.version")
          }

          // seed4j-needle-gradle-plugins-configurations
          """
        );
    }

    @Test
    void shouldDeclareCommunityPluginWithDifferentGroupIdAndPluginIdInBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        AddGradlePlugin.builder().plugin(dockerGradlePluginDependency()).buildProfile(localBuildProfile()).build()
      );

      assertThat(versionCatalogContent(projectFolder)).contains("gradle-docker-plugin = { module = \"com.bmuschko:gradle-docker-plugin\"");
      assertThat(pluginBuildGradleContent(projectFolder)).contains("implementation(libs.gradle.docker.plugin");
      assertThat(scriptPluginContent(projectFolder, localBuildProfile()))
        .contains(
          """
          import java.util.Properties
          // seed4j-needle-gradle-imports
          """
        )
        .contains(
          """
          plugins {
            java
            id("com.bmuschko.docker-remote-api")
            // seed4j-needle-gradle-plugins
          }
          """
        );
    }

    @Test
    void shouldDeclareAndConfigureCorePluginAndAddImportInBuildGradleProfileFile() {
      Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/gradle-with-local-profile");

      new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
        AddGradlePlugin.builder().plugin(checkstyleGradleProfilePlugin()).buildProfile(localBuildProfile()).build()
      );

      assertThat(scriptPluginContent(projectFolder, localBuildProfile()))
        .contains(
          """
          import java.util.Properties
          // seed4j-needle-gradle-imports
          """
        )
        .contains(
          """
          plugins {
            java
            checkstyle
            // seed4j-needle-gradle-plugins
          }
          """
        )
        .contains(
          """
          checkstyle {
            toolVersion = libs.versions.checkstyle.get()
          }
          """
        );
    }
  }

  @Test
  void addMavenBuildExtensionShouldNotBeHandled() {
    Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty");

    GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
      Indentation.DEFAULT,
      projectFolder,
      emptyModuleContext(),
      files,
      fileReplacer
    );
    AddMavenBuildExtension command = new AddMavenBuildExtension(mavenBuildExtensionWithSlug());
    assertThatCode(() -> gradleCommandHandler.handle(command)).doesNotThrowAnyException();
  }

  @Test
  void addAddDirectMavenPluginShouldNotBeHandled() {
    Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty");

    GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
      Indentation.DEFAULT,
      projectFolder,
      emptyModuleContext(),
      files,
      fileReplacer
    );
    AddDirectMavenPlugin command = AddDirectMavenPlugin.builder().plugin(mavenEnforcerPlugin()).build();
    assertThatCode(() -> gradleCommandHandler.handle(command)).doesNotThrowAnyException();
  }

  @Test
  void addAddBuildPluginManagementShouldNotBeHandled() {
    Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty");

    GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
      Indentation.DEFAULT,
      projectFolder,
      emptyModuleContext(),
      files,
      fileReplacer
    );
    AddMavenPluginManagement command = AddMavenPluginManagement.builder().plugin(mavenEnforcerPlugin()).build();
    assertThatCode(() -> gradleCommandHandler.handle(command)).doesNotThrowAnyException();
  }

  @Test
  void shouldAddGradleFreeConfigurationBlock() {
    Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");

    new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
      new AddGradleConfiguration(
        """
        tasks.build {
          dependsOn("processResources")
        }

        tasks.processResources {
          val springProfilesActive = project.extra["springProfilesActive"] as String
          filesMatching("**/*.yml") {
            filter { it.replace("@spring.profiles.active@", springProfilesActive) }
          }
          filesMatching("**/*.properties") {
            filter { it.replace("@spring.profiles.active@", springProfilesActive) }
          }
        }
        """
      )
    );

    assertThat(buildGradleContent(projectFolder)).contains(
      """
      tasks.build {
        dependsOn("processResources")
      }

      tasks.processResources {
        val springProfilesActive = project.extra["springProfilesActive"] as String
        filesMatching("**/*.yml") {
          filter { it.replace("@spring.profiles.active@", springProfilesActive) }
        }
        filesMatching("**/*.properties") {
          filter { it.replace("@spring.profiles.active@", springProfilesActive) }
        }
      }

      // seed4j-needle-gradle-free-configuration-blocks\
      """
    );
  }

  @Test
  void shouldNotDuplicateExistingGradleFreeConfigurationBlock() {
    Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");
    GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
      Indentation.DEFAULT,
      projectFolder,
      emptyModuleContext(),
      files,
      fileReplacer
    );
    gradleCommandHandler.handle(
      new AddGradleConfiguration(
        """
        tasks.build {
          dependsOn("processResources")
        }\
        """
      )
    );

    gradleCommandHandler.handle(
      new AddGradleConfiguration(
        """
        tasks.build {
          dependsOn("processResources")
        }\
        """
      )
    );

    assertThat(buildGradleContent(projectFolder)).containsOnlyOnce(
      """
      tasks.build {
        dependsOn("processResources")
      }\
      """
    );
  }

  @Test
  void shouldAddTasksTestInstruction() {
    Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");

    new GradleCommandHandler(Indentation.DEFAULT, projectFolder, emptyModuleContext(), files, fileReplacer).handle(
      new AddGradleTasksTestInstruction(
        """
        dependsOn("testNpm")\
        """
      )
    );

    assertThat(buildGradleContent(projectFolder)).contains(
      """
      tasks.test {
        filter {
          includeTestsMatching("**Test*")
          excludeTestsMatching("**IT*")
          excludeTestsMatching("**CucumberTest*")
        }
        useJUnitPlatform()
        dependsOn("testNpm")
        // seed4j-needle-gradle-tasks-test
      }
      """
    );
  }

  @Test
  void shouldNotDuplicateExistingTasksTestInstruction() {
    Seed4JProjectFolder projectFolder = projectFrom("src/test/resources/projects/empty-gradle");
    GradleCommandHandler gradleCommandHandler = new GradleCommandHandler(
      Indentation.DEFAULT,
      projectFolder,
      emptyModuleContext(),
      files,
      fileReplacer
    );
    gradleCommandHandler.handle(
      new AddGradleTasksTestInstruction(
        """
        dependsOn("testNpm")\
        """
      )
    );

    gradleCommandHandler.handle(
      new AddGradleTasksTestInstruction(
        """
        dependsOn("testNpm")\
        """
      )
    );

    assertThat(buildGradleContent(projectFolder)).contains(
      """
      tasks.test {
        filter {
          includeTestsMatching("**Test*")
          excludeTestsMatching("**IT*")
          excludeTestsMatching("**CucumberTest*")
        }
        useJUnitPlatform()
        dependsOn("testNpm")
        // seed4j-needle-gradle-tasks-test
      }
      """
    );
  }

  private static String buildGradleContent(Seed4JProjectFolder projectFolder) {
    return content(Path.of(projectFolder.get()).resolve("build.gradle.kts"));
  }

  private static String versionCatalogContent(Seed4JProjectFolder projectFolder) {
    return contentNormalizingNewLines(Path.of(projectFolder.get()).resolve("gradle/libs.versions.toml"));
  }

  private static String pluginBuildGradleContent(Seed4JProjectFolder projectFolder) {
    return content(Path.of(projectFolder.get()).resolve("buildSrc/build.gradle.kts"));
  }

  private static String scriptPluginContent(Seed4JProjectFolder projectFolder, BuildProfileId buildProfileId) {
    return content(Path.of(projectFolder.get()).resolve("buildSrc/src/main/kotlin/profile-%s.gradle.kts".formatted(buildProfileId)));
  }

  private static void assertFileExists(Seed4JProjectFolder projectFolder, String other, String description) {
    Path profileGradlePath = Path.of(projectFolder.get()).resolve(other);
    assertThat(Files.exists(profileGradlePath)).as(description, profileGradlePath.toString()).isTrue();
  }

  private static AddJavaAnnotationProcessor addSpringBootStarterAnnotationProcessor() {
    return new AddJavaAnnotationProcessor(
      javaAnnotationProcessor().groupId("org.springframework.boot").artifactId("spring-boot-starter").build()
    );
  }
}
