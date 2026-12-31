package com.seed4j.engine.apply;

import static com.seed4j.api.Seed4JModule.Seed4JModuleBuilder;
import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.buildProfileActivation;
import static com.seed4j.api.Seed4JModule.buildProfileId;
import static com.seed4j.api.Seed4JModule.buildPropertyKey;
import static com.seed4j.api.Seed4JModule.buildPropertyValue;
import static com.seed4j.api.Seed4JModule.comment;
import static com.seed4j.api.Seed4JModule.dependencyId;
import static com.seed4j.api.Seed4JModule.fileStart;
import static com.seed4j.api.Seed4JModule.filesWithExtension;
import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.gradleCommunityPlugin;
import static com.seed4j.api.Seed4JModule.gradleCorePlugin;
import static com.seed4j.api.Seed4JModule.gradleProfilePlugin;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.javaAnnotationProcessor;
import static com.seed4j.api.Seed4JModule.javaDependency;
import static com.seed4j.api.Seed4JModule.lineBeforeRegex;
import static com.seed4j.api.Seed4JModule.lineBeforeText;
import static com.seed4j.api.Seed4JModule.mavenBuildExtension;
import static com.seed4j.api.Seed4JModule.mavenPlugin;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.packageName;
import static com.seed4j.api.Seed4JModule.path;
import static com.seed4j.api.Seed4JModule.pluginExecution;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.api.Seed4JModule.regex;
import static com.seed4j.api.Seed4JModule.scriptCommand;
import static com.seed4j.api.Seed4JModule.scriptKey;
import static com.seed4j.api.Seed4JModule.text;
import static com.seed4j.api.Seed4JModule.to;
import static com.seed4j.api.Seed4JModule.versionSlug;
import static com.seed4j.engine.apply.Seed4JModulesFixture.propertiesBuilder;
import static com.seed4j.engine.apply.Seed4JModulesFixture.testModuleProperties;
import static com.seed4j.engine.nodejs.TestNodePackagesVersionSource.ANGULAR;
import static com.seed4j.engine.nodejs.TestNodePackagesVersionSource.COMMON;

import com.seed4j.api.Seed4JFeatureSlug;
import com.seed4j.api.Seed4JModule;
import com.seed4j.api.Seed4JModuleContext;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.Seed4JModuleUpgrade;
import com.seed4j.api.buildproperties.BuildProperty;
import com.seed4j.api.buildproperties.PropertyKey;
import com.seed4j.api.buildproperties.PropertyValue;
import com.seed4j.api.gradleplugin.GradleMainBuildPlugin;
import com.seed4j.api.gradleplugin.GradlePlugin;
import com.seed4j.api.gradleplugin.GradleProfilePlugin;
import com.seed4j.api.javabuild.ArtifactId;
import com.seed4j.api.javabuild.GroupId;
import com.seed4j.api.javabuild.MavenBuildExtension;
import com.seed4j.api.javabuild.command.AddDirectJavaDependency;
import com.seed4j.api.javabuild.command.JavaBuildCommands;
import com.seed4j.api.javabuild.command.RemoveDirectJavaDependency;
import com.seed4j.api.javabuild.command.SetVersion;
import com.seed4j.api.javabuildprofile.BuildProfileId;
import com.seed4j.api.javadependency.DependencyId;
import com.seed4j.api.javadependency.JavaAnnotationProcessor;
import com.seed4j.api.javadependency.JavaDependenciesVersions;
import com.seed4j.api.javadependency.JavaDependency;
import com.seed4j.api.javadependency.JavaDependency.JavaDependencyOptionalValueBuilder;
import com.seed4j.api.javadependency.JavaDependencyScope;
import com.seed4j.api.javadependency.JavaDependencyType;
import com.seed4j.api.javadependency.JavaDependencyVersion;
import com.seed4j.api.javaproperties.ApplicationPropertiesFile;
import com.seed4j.api.javaproperties.ApplicationProperty;
import com.seed4j.api.mavenplugin.MavenPlugin;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.engine.Seed4JModulesToApply;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Seed4JEngineFixture {

  public static final ApplicationPropertiesFile MAIN_PROPERTIES_FILE = ApplicationPropertiesFile.named("application").in(
    "src/main/resources/config/",
    "src/main/resources/"
  );
  public static final ApplicationPropertiesFile MAIN_BOOTSTRAP_PROPERTIES_FILE = ApplicationPropertiesFile.named("bootstrap").in(
    "src/main/resources/config/",
    "src/main/resources/"
  );
  public static final ApplicationPropertiesFile TEST_PROPERTIES_FILE = ApplicationPropertiesFile.named("application").in(
    "src/test/resources/config/",
    "src/test/resources/"
  );
  public static final ApplicationPropertiesFile TEST_BOOTSTRAP_PROPERTIES_FILE = ApplicationPropertiesFile.named("bootstrap").in(
    "src/test/resources/config/",
    "src/test/resources/"
  );

  private static final Logger log = LoggerFactory.getLogger(Seed4JEngineFixture.class);

  private Seed4JEngineFixture() {}

  public static Seed4JModule moduleSecond(Seed4JModuleProperties properties) {
    // @formatter:off
    return moduleBuilder(properties)
    .javaDependencies()
      .addDependency(reflectionsDependency(JavaDependencyScope.COMPILE))
      .addDependencyManagement(commonsLang3DependencyManagement(JavaDependencyScope.IMPORT))
      .and()
     .build();
    // @formatter:on
  }

  public static Seed4JModule module() {
    Seed4JModuleProperties properties = testModuleProperties();
    // @formatter:off
    return moduleBuilder(properties)
    .context()
      .put("packageName", "com.test.myapp")
      .and()
    .files()
      .add(from("init/gitignore"), to(".gitignore"))
      .addExecutable(from("init/.husky/pre-commit"), to(".husky/pre-commit"))
      .batch(from("init/.husky"), to("scripts"))
        .addExecutable("pre-commit")
        .and()
      .batch(from("batch"), to("scripts"))
        .addExecutableTemplate("start.sh")
        .and()
      .batch(from("server/javatool/base/main/error"), to("src/main/java/com/company/myapp/errors"))
        .addTemplate("Assert.java.mustache")
        .addTemplate("AssertionException.java.mustache")
        .and()
      .add(from("server/springboot/core/main/MainApp.java.mustache"), to("src/main/java/com/company/myapp/MyApp.java"))
      .add(from("init/README.md.mustache"), to("README.md"))
      .move(path("dummy.txt"), to("dummy.json"))
      .and()
    .with(documentation("Cucumber integration", "cucumber-integration"))
    .with(documentation("Another cucumber integration", "another-cucumber-integration"))
    .startupCommands()
      .dockerCompose("src/main/docker/sonar.yml")
      .maven("clean verify sonar:sonar")
      .gradle("clean build sonarqube --info")
      .and()
    .mandatoryReplacements()
      .in(path("src/main/java/com/company/myapp/errors/Assert.java"))
        .add(text("Ensure that the input is not null"), "Dummy replacement")
        .add(regex("will be displayed in an [^ ]+ message"), "Another dummy replacement")
        .add(lineBeforeText("import java.util.Objects;"), "import java.util.Collection;")
        .and()
      .and()
    .optionalReplacements()
      .in(path("src/main/java/com/company/myapp/errors/Assert.java"))
        .add(text("Ensure that the given collection is not empty"), "Dummy collection replacement")
        .add(regex("if the collection is [^ ]+ or empty"), "Another dummy collection replacement")
        .add(lineBeforeRegex("public static final class IntegerAsserter\\s*\\{"), "  // Dummy comment")
        .add(lineBeforeText("import java.time.Instant;"), "import java.math.BigDecimal;")
        .and()
      .in(path("dummy"))
        .add(text("Ensure that the input is not null"), "Dummy replacement")
        .and()
      .and()
    .javaBuildProperties()
      .set(buildPropertyKey("spring-profiles-active"), buildPropertyValue("local"))
      .and()
    .javaDependencies()
      .removeDependency(dependencyId("net.logstash.logback", "logstash-logback-encoder"))
      .addDependency(reflectionsDependency(JavaDependencyScope.TEST))
      .addDependency(groupId("org.springframework.boot"), artifactId("spring-boot-starter"))
      .addDependency(groupId("io.jsonwebtoken"), artifactId("jjwt-api"), versionSlug("json-web-token.version"))
      .addDependency(optionalTestDependency())
      .addDependency(springBootStarterWebDependency())
      .addDependencyManagement(commonsLang3DependencyManagement(JavaDependencyScope.TEST))
      .addDependencyManagement(springBootDependencyManagement())
      .addDependencyManagement(springBootDefaultTypeDependencyManagement())
      .removeDependencyManagement(dependencyId("org.springdoc", "springdoc-openapi-ui"))
      .and()
    .javaCompiler()
      .addAnnotationProcessor(hibernateAnnotationProcessor())
      .removeAnnotationProcessor(googleAutoServiceAnnotationProcessor().id())
      .and()
    .mavenPlugins()
      .pluginManagement(mavenEnforcerPluginManagement())
      .plugin(mavenEnforcerPlugin())
      .plugin(asciidoctorPlugin())
      .and()
    .gradleConfigurations()
      .addConfiguration(
        """
        tasks.build {
          dependsOn("processResources")
        }

        tasks.processResources {
          val springProfilesActive = project.extra["springProfilesActive"] as String
          filesMatching("**/*.yml", "**/*.properties") {
            filter {
              it.replace("@spring.profiles.active@", springProfilesActive)
            }
          }
        }
        """
      )
      .and()
    .gradlePlugins()
      .plugin(jacocoGradlePlugin())
      .plugin(checkstyleGradlePlugin())
      .and()
    .gradleConfigurations()
      .addTasksTestInstruction(
        """
        finalizedBy("jacocoTestReport")\
        """
      )
    .and()
    .javaBuildProfiles()
      .addProfile(localBuildProfile())
        .activation(buildProfileActivation().activeByDefault(false))
        .properties()
          .set(buildPropertyKey("spring.profiles.active"), buildPropertyValue("local"))
          .and()
        .mavenPlugins()
          .pluginManagement(mavenEnforcerPluginManagement())
          .plugin(mavenEnforcerPlugin())
          .and()
        .gradleProfilePlugins()
          .plugin(checkstyleGradleProfilePlugin())
          .plugin(gitPropertiesGradleProfilePlugin())
          .and()
        .javaDependencies()
          .addTestDependency(groupId("org.cassandraunit"), artifactId("cassandra-unit"), versionSlug("cassandraunit"))
          .removeDependency(dependencyId("org.springframework.boot", "spring-boot-starter-webmvc"))
          .removeDependencyManagement(dependencyId("org.springframework.boot", "spring-boot-starter-webmvc"))
          .and()
        .and()
      .and()
    .packageJson()
      .addScript(scriptKey("build"), scriptCommand("ng build --output-path={{projectBuildDirectory}}/classes/static"))
      .addScript(scriptKey("serve"), scriptCommand("tikui-core serve"))
      .addDependency(packageName("@angular/animations"), ANGULAR, packageName("@angular/core"))
      .addDevDependency(packageName("@playwright/test"), COMMON)
      .and()
    .preActions()
      .add(() -> log.debug("Applying fixture module"))
      .add(() -> log.debug("You shouldn't add this by default in your modules :D"))
      .and()
    .postActions()
      .add(() -> log.debug("Fixture module applied"))
      .add(context -> log.debug("Applied on {}", context.projectFolder().get()))
      .and()
    .applicationProperties(MAIN_PROPERTIES_FILE)
      .comment(propertyKey("springdoc.swagger-ui.operationsSorter"), comment("This is a comment"))
      .set(propertyKey("springdoc.swagger-ui.operationsSorter"), propertyValue("alpha"))
      .and()
    .applicationProperties(MAIN_PROPERTIES_FILE.profile("local"))
      .comment(propertyKey("springdoc.swagger-ui.tryItOutEnabled"), comment("This is a comment"))
      .set(propertyKey("springdoc.swagger-ui.tryItOutEnabled"), propertyValue("false"))
      .and()
    .applicationProperties(TEST_PROPERTIES_FILE.profile("test"))
      .comment(propertyKey("springdoc.swagger-ui.operationsSorter"), comment("This is a comment"))
      .set(propertyKey("springdoc.swagger-ui.operationsSorter"), propertyValue("test"))
      .and()
    .applicationProperties(TEST_PROPERTIES_FILE.profile("local"))
      .comment(propertyKey("springdoc.swagger-ui"), comment("Swagger properties"))
      .comment(propertyKey("springdoc.swagger-ui.tryItOutEnabled"), comment("This is a comment"))
      .set(propertyKey("springdoc.swagger-ui.tryItOutEnabled"), propertyValue("test"))
      .set(propertyKey("springdoc.swagger-ui.operationsSorter"), propertyValue("test"))
      .set(propertyKey("springdoc.swagger-ui.tagsSorter"), propertyValue("test"))
      .set(propertyKey("springdoc.swagger-ui.tryItOutEnabled"), propertyValue("test"))
      .and()
    .springTestFactories()
      .append(propertyKey("o.s.c.ApplicationListener"), propertyValue("c.m.m.MyListener1"))
      .append(propertyKey("o.s.c.ApplicationListener"), propertyValue("c.m.m.MyListener2"))
      .and()
    .gitIgnore()
      .comment("Comment")
      .pattern(".my-hidden-folder/*")
      .and()
    .build();
    // @formatter:on
  }

  private static JavaDependency reflectionsDependency(JavaDependencyScope scope) {
    return javaDependency().groupId("org.reflections").artifactId("reflections").versionSlug("reflections").scope(scope).build();
  }

  private static JavaDependency commonsLang3DependencyManagement(JavaDependencyScope scope) {
    return javaDependency()
      .groupId("org.apache.commons")
      .artifactId("commons-lang3")
      .versionSlug("commons-lang3.version")
      .scope(scope)
      .build();
  }

  public static JavaDependency springBootStarterWebDependency() {
    return javaDependency()
      .groupId("org.springframework.boot")
      .artifactId("spring-boot-starter-webmvc")
      .dependencySlug("spring-boot-starter-webmvc")
      .addExclusion(groupId("org.springframework.boot"), artifactId("spring-boot-starter-tomcat"))
      .build();
  }

  public static JavaDependency springBootDependencyManagement() {
    return javaDependency()
      .groupId("org.springframework.boot")
      .artifactId("spring-boot-dependencies")
      .versionSlug("spring-boot.version")
      .scope(JavaDependencyScope.IMPORT)
      .type(JavaDependencyType.POM)
      .build();
  }

  public static JavaDependency springBootDefaultTypeDependencyManagement() {
    return javaDependency()
      .groupId("org.springframework.boot")
      .artifactId("spring-boot-dependencies")
      .versionSlug("spring-boot.version")
      .scope(JavaDependencyScope.IMPORT)
      .build();
  }

  public static DependencyId springBootDependencyId() {
    return DependencyId.builder()
      .groupId(groupId("org.springframework.boot"))
      .artifactId(artifactId("spring-boot-dependencies"))
      .type(JavaDependencyType.POM)
      .build();
  }

  public static JavaDependency defaultVersionDependency() {
    return javaDependency().groupId("org.springframework.boot").artifactId("spring-boot-starter").build();
  }

  public static JavaDependency dependencyWithVersion() {
    return javaDependency().groupId("io.jsonwebtoken").artifactId("jjwt-jackson").versionSlug("json-web-token").build();
  }

  public static JavaDependency dependencyWithVersionAndExclusion() {
    return javaDependency()
      .groupId("io.jsonwebtoken")
      .artifactId("jjwt-jackson")
      .versionSlug("json-web-token")
      .addExclusion(DependencyId.of(new GroupId("com.fasterxml.jackson.core"), new ArtifactId("jackson-databind")))
      .build();
  }

  public static JavaAnnotationProcessor googleAutoServiceAnnotationProcessor() {
    return javaAnnotationProcessor()
      .groupId("com.google.auto.service")
      .artifactId("auto-service")
      .versionSlug("google-auto-service")
      .build();
  }

  public static JavaAnnotationProcessor hibernateAnnotationProcessor() {
    return javaAnnotationProcessor().groupId("org.hibernate.orm").artifactId("hibernate-processor").build();
  }

  public static JavaBuildCommands javaDependenciesCommands() {
    SetVersion setVersion = new SetVersion(springBootVersion());
    RemoveDirectJavaDependency remove = new RemoveDirectJavaDependency(
      DependencyId.of(new GroupId("spring-boot"), new ArtifactId("1.2.3"))
    );
    AddDirectJavaDependency add = new AddDirectJavaDependency(optionalTestDependency());

    return new JavaBuildCommands(List.of(setVersion, remove, add));
  }

  public static JavaDependency optionalTestDependency() {
    return optionalTestDependencyBuilder().build();
  }

  public static MavenBuildExtension mavenBuildExtensionWithSlug() {
    return mavenBuildExtension().groupId("kr.motd.maven").artifactId("os-maven-plugin").versionSlug("os-maven-plugin.version").build();
  }

  public static JavaDependencyOptionalValueBuilder optionalTestDependencyBuilder() {
    return javaDependency()
      .groupId("org.junit.jupiter")
      .artifactId("junit-jupiter-engine")
      .versionSlug("spring-boot")
      .classifier("test")
      .scope(JavaDependencyScope.TEST)
      .optional();
  }

  public static DependencyId jsonWebTokenDependencyId() {
    return DependencyId.of(new GroupId("io.jsonwebtoken"), new ArtifactId("jjwt-api"));
  }

  public static BuildProfileId localBuildProfile() {
    return buildProfileId("local");
  }

  public static BuildProperty springProfilesActiveProperty() {
    return new BuildProperty(new PropertyKey("spring.profiles.active"), new PropertyValue("local"));
  }

  public static Seed4JModuleContext context() {
    return Seed4JModuleContext.builder(emptyModuleBuilder()).put("packageName", "com.test.myapp").build();
  }

  public static Seed4JModuleBuilder emptyModuleBuilder() {
    return moduleBuilder(testModuleProperties());
  }

  public static Seed4JModuleContext emptyModuleContext() {
    return Seed4JModuleContext.builder(emptyModuleBuilder()).build();
  }

  public static JavaDependenciesVersions currentJavaDependenciesVersion() {
    return new JavaDependenciesVersions(List.of(springBootVersion(), problemVersion(), mavenEnforcerVersion(), jsonWebTokenVersion()));
  }

  public static JavaDependencyVersion jsonWebTokenVersion() {
    return new JavaDependencyVersion("json-web-token", "1.2.3");
  }

  private static JavaDependencyVersion problemVersion() {
    return new JavaDependencyVersion("problem-spring", "3.4.5");
  }

  public static JavaDependencyVersion springBootVersion() {
    return new JavaDependencyVersion("spring-boot", "1.2.3");
  }

  public static JavaDependencyVersion mavenEnforcerVersion() {
    return new JavaDependencyVersion("maven-enforcer-plugin", "1.1.1");
  }

  public static Seed4JModuleProperties allProperties() {
    return new Seed4JModuleProperties(
      "/test",
      true,
      Map.of(
        "packageName",
        "com.seed4j.growth",
        "indentSize",
        2,
        "projectName",
        "Seed4J project",
        "baseName",
        "seed4j",
        "optionalString",
        "optional",
        "mandatoryInteger",
        42,
        "mandatoryBoolean",
        true,
        "optionalBoolean",
        true
      )
    );
  }

  public static ApplicationProperty springLocalMainProperty() {
    return new ApplicationProperty(
      MAIN_PROPERTIES_FILE.profile("local"),
      propertyKey("springdoc.swagger-ui.operationsSorter"),
      propertyValue("alpha", "beta")
    );
  }

  public static ApplicationProperty springMainProperty() {
    return new ApplicationProperty(
      MAIN_PROPERTIES_FILE,
      propertyKey("springdoc.swagger-ui.operationsSorter"),
      propertyValue("alpha", "beta")
    );
  }

  public static ApplicationProperty springTestProperty() {
    return new ApplicationProperty(
      TEST_PROPERTIES_FILE,
      propertyKey("springdoc.swagger-ui.operationsSorter"),
      propertyValue("alpha", "beta")
    );
  }

  public static MavenPlugin mavenEnforcerPluginManagement() {
    return mavenPlugin()
      .groupId("org.apache.maven.plugins")
      .artifactId("maven-enforcer-plugin")
      .versionSlug("maven-enforcer-plugin")
      .addDependency(dependencyWithVersionAndExclusion())
      .addDependency(groupId("io.jsonwebtoken"), artifactId("jjwt-jackson"), versionSlug("json-web-token"))
      .addExecution(pluginExecution().goals("enforce").id("enforce-versions"))
      .addExecution(
        pluginExecution()
          .goals("enforce")
          .id("enforce-dependencyConvergence")
          .configuration(
            """
            <rules>
              <DependencyConvergence/>
            </rules>
            <fail>false</fail>
            """
          )
      )
      .configuration(
        """
        <rules>
          <requireMavenVersion>
            <message>You are running an older version of Maven. Seed4J requires at least Maven ${maven.version}</message>
            <version>[${maven.version},)</version>
          </requireMavenVersion>
          <requireJavaVersion>
              <message>You are running an incompatible version of Java. Seed4J engine supports JDK 25+.</message>
              <version>[${java.version},)</version>
          </requireJavaVersion>
        </rules>
        """
      )
      .build();
  }

  public static GradleMainBuildPlugin jacocoGradlePlugin() {
    return gradleCorePlugin()
      .id("jacoco")
      .toolVersionSlug("jacoco")
      .configuration(
        """
        jacoco {
          toolVersion = libs.versions.jacoco.get()
        }

        tasks.jacocoTestReport {
          dependsOn("test", "integrationTest")
          reports {
            xml.required.set(true)
            html.required.set(false)
          }
          executionData.setFrom(fileTree(buildDir).include("**/jacoco/test.exec", "**/jacoco/integrationTest.exec"))
        }
        """
      )
      .build();
  }

  public static GradleMainBuildPlugin checkstyleGradlePlugin() {
    return gradleCorePlugin()
      .id("checkstyle")
      .toolVersionSlug("checkstyle")
      .withBuildGradleImport("java.util.Properties")
      .configuration(
        """
        checkstyle {
          toolVersion = libs.versions.checkstyle.get()
        }
        """
      )
      .build();
  }

  public static GradleProfilePlugin checkstyleGradleProfilePlugin() {
    return gradleCorePlugin()
      .id("checkstyle")
      .toolVersionSlug("checkstyle")
      .withBuildGradleImport("java.util.Properties")
      .configuration(
        """
        checkstyle {
          toolVersion = libs.versions.checkstyle.get()
        }
        """
      )
      .build();
  }

  public static GradlePlugin nodeGradlePlugin() {
    return gradleCommunityPlugin()
      .id("com.github.node-gradle.node")
      .pluginSlug("node-gradle")
      .versionSlug("node-gradle")
      .withBuildGradleImport("com.github.gradle.node.npm.task.NpmTask")
      .configuration(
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
      )
      .build();
  }

  public static GradleProfilePlugin gitPropertiesGradleProfilePlugin() {
    return gradleProfilePlugin()
      .id("com.gorylenko.gradle-git-properties")
      .dependency(groupId("com.gorylenko.gradle-git-properties"), artifactId("gradle-git-properties"))
      .versionSlug("git-properties")
      .configuration(
        """
        gitProperties {
          failOnNoGitDirectory = false
          keys = listOf("git.branch", "git.commit.id.abbrev", "git.commit.id.describe", "git.build.version")
        }
        """
      )
      .build();
  }

  public static GradleProfilePlugin dockerGradlePluginDependency() {
    return gradleProfilePlugin()
      .id("com.bmuschko.docker-remote-api")
      .dependency(groupId("com.bmuschko"), artifactId("gradle-docker-plugin"))
      .versionSlug("docker-plugin")
      .withBuildGradleImport("java.util.Properties")
      .build();
  }

  public static JavaDependencyVersion checkstyleToolVersion() {
    return new JavaDependencyVersion("checkstyle", "8.42.1");
  }

  public static MavenPlugin mavenEnforcerPlugin() {
    return mavenPlugin().groupId("org.apache.maven.plugins").artifactId("maven-enforcer-plugin").build();
  }

  public static MavenPlugin asciidoctorPlugin() {
    GroupId asciidoctorGroupId = new GroupId("org.asciidoctor");
    return mavenPlugin()
      .groupId(asciidoctorGroupId)
      .artifactId("asciidoctor-maven-plugin")
      .addDependency(javaDependency().groupId(asciidoctorGroupId).artifactId("asciidoctorj-screenshot").build())
      .addDependency(javaDependency().groupId(asciidoctorGroupId).artifactId("asciidoctorj-diagram").build())
      .build();
  }

  public static Seed4JModulesToApply modulesToApply() {
    return new Seed4JModulesToApply(
      List.of(moduleSlug("maven-java"), moduleSlug("init")),
      propertiesBuilder("/dummy")
        .projectName("Growth Project")
        .basePackage("com.seed4j.growth")
        .put("baseName", "growth")
        .put("serverPort", 8080)
        .build()
    );
  }

  public static Seed4JModuleSlug moduleSlug(String slug) {
    return new Seed4JModuleSlug(slug);
  }

  public static Seed4JFeatureSlug featureSlug(String slug) {
    return new Seed4JFeatureSlug(slug);
  }

  public static Seed4JModuleUpgrade upgrade() {
    return Seed4JModuleUpgrade.builder()
      .doNotAdd(to(".husky/pre-commit"))
      .delete(path("documentation/cucumber-integration.md"))
      .replace(filesWithExtension("java"), fileStart(), "// This is an updated file\n\n")
      .build();
  }

  // the documentation shortcut of seed4j-core-modules, written with the API: a file linked from the README
  private static Consumer<Seed4JModuleBuilder> documentation(String title, String filename) {
    String target = "documentation/" + filename + ".md";

    return builder ->
      builder
        .files()
        .add(from("server/springboot/cucumber/cucumber.md.mustache"), to(target))
        .and()
        .optionalReplacements()
        .in(path("README.md"))
        .add(lineBeforeText("\n<!-- seed4j-needle-documentation -->"), "- [" + title + "](" + target + ")");
  }
}
