package com.seed4j.modules.server.springboot.seed4jextension;

import static com.seed4j.api.Seed4JModule.Seed4JModuleBuilder;
import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.javaAnnotationProcessor;
import static com.seed4j.api.Seed4JModule.javaDependency;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.to;
import static com.seed4j.api.Seed4JModule.toSrcMainJava;
import static com.seed4j.api.Seed4JModule.toSrcMainResources;
import static com.seed4j.api.Seed4JModule.toSrcTestJava;
import static com.seed4j.api.Seed4JModule.versionSlug;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentation;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JDestination;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.javadependency.JavaDependency;
import com.seed4j.api.javadependency.JavaDependencyScope;
import com.seed4j.api.properties.Seed4JModuleProperties;
import java.util.function.Consumer;

class Seed4JExtensionModuleFactory {

  private static final String SEED4J = "seed4j";
  private static final String COM_SEED4J = "com.seed4j";
  private static final String DOMAIN = "domain";
  private static final String AUTO_SERVICE_GROUP = "com.google.auto.service";
  private static final String AUTO_SERVICE = "auto-service";
  private static final String SHARED = "shared";
  private static final String INFRASTRUCTURE = "infrastructure";
  private static final String SECONDARY = "secondary";
  private static final String DEPENDENCIES = "dependencies";

  private static final Seed4JSource SOURCE = from("server/springboot/seed4j-extension");
  private static final Seed4JSource MAIN_SOURCE = SOURCE.append("main");
  private static final Seed4JSource SLUG_SOURCE = MAIN_SOURCE.append(SHARED).append("slug");

  private static final Seed4JSource DEPENDENCIES_MAIN_SOURCE = MAIN_SOURCE.append(SHARED).append(DEPENDENCIES);
  private static final Seed4JSource TEST_SOURCE = SOURCE.append("test");
  private static final Seed4JSource DEPENDENCIES_TEST_SOURCE = TEST_SOURCE.append(SHARED).append(DEPENDENCIES);
  private static final Seed4JSource CUCUMBER_SOURCE = from("server/springboot/cucumber");

  private static final String PACKAGE_INFO_JAVA = "package-info.java";

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .context()
        .put("baseName", properties.projectBaseName().capitalized())
        .put("dasherizedBaseName", properties.projectBaseName().kebabCase())
        .and()
      .with(documentation(documentationTitle("Module creation"), SOURCE.template("module-creation.md")))
      .javaDependencies()
        .addDependency(seed4jApiDependency())
        .addDependency(seed4jTestToolsDependency())
        .addDependency(autoServiceAnnotationsDependency())
        .addTestDependency(groupId("com.approvaltests"), artifactId("approvaltests"), versionSlug("approvaltests"))
      .and()
      .javaCompiler()
        .addAnnotationProcessor(javaAnnotationProcessor().groupId(AUTO_SERVICE_GROUP).artifactId("auto-service").versionSlug(AUTO_SERVICE).build())
        .and()
      .with(cucumberBuilder(properties))
      .with(dependenciesReadersBuilder(properties))
      .with(slugBuilder(properties))
      .build();
    // @formatter:on
  }

  private Consumer<Seed4JModuleBuilder> cucumberBuilder(Seed4JModuleProperties properties) {
    String packagePath = properties.packagePath();
    Seed4JDestination cucumberDestination = toSrcTestJava().append(packagePath).append("cucumber");

    // @formatter:off
    return builder -> builder
      .files()
        .nullMarkedJavaPackage(cucumberDestination)
        .add(TEST_SOURCE.template("CucumberTest.java"), cucumberDestination.append("CucumberTest.java"))
        .add(CUCUMBER_SOURCE.file("gitkeep"), to("src/test/features/.gitkeep"));
    // @formatter:on
  }

  private Consumer<Seed4JModuleBuilder> dependenciesReadersBuilder(Seed4JModuleProperties properties) {
    String packagePath = properties.packagePath();
    String baseName = properties.projectBaseName().capitalized();
    Seed4JDestination npmMainDestination = toSrcMainJava().append(packagePath).append(SHARED).append(DEPENDENCIES);
    Seed4JDestination npmTestDestination = toSrcTestJava().append(packagePath).append(SHARED).append(DEPENDENCIES);

    // @formatter:off
    return builder -> builder
        .context()
          .put("baseNameUpperCased", properties.projectBaseName().upperCased())
          .put("baseNameKebabCased", properties.projectBaseName().kebabCase())
          .and()
        .files()
          .add(DEPENDENCIES_MAIN_SOURCE.template(PACKAGE_INFO_JAVA), npmMainDestination.append(PACKAGE_INFO_JAVA))
          .nullMarkedJavaPackage(npmMainDestination.append(DOMAIN))
          .nullMarkedJavaPackage(npmMainDestination.append(INFRASTRUCTURE).append(SECONDARY))
          .add(
            DEPENDENCIES_MAIN_SOURCE.append(DOMAIN).template("NodePackagesVersionSource.java"),
            npmMainDestination.append(DOMAIN).append(baseName + "NodePackagesVersionSource.java")
          )
          .add(
            DEPENDENCIES_MAIN_SOURCE.append(INFRASTRUCTURE).append(SECONDARY).template("DependenciesVersions.java"),
            npmMainDestination.append(INFRASTRUCTURE).append(SECONDARY).append(baseName + "DependenciesVersions.java")
          )
          .add(
            DEPENDENCIES_TEST_SOURCE.append(INFRASTRUCTURE).append(SECONDARY).template("DependenciesVersionsTest.java"),
            npmTestDestination.append(INFRASTRUCTURE).append(SECONDARY).append(baseName + "DependenciesVersionsTest.java")
          )
          .add(
            SOURCE.file("package.json"),
            toSrcMainResources()
              .append("generator")
              .append(properties.projectBaseName().kebabCase() + "-dependencies")
              .append(properties.projectBaseName().kebabCase())
              .append("package.json")
          )
          .add(
            SOURCE.file("pom.xml.mustache"),
            toSrcMainResources().append("generator").append(properties.projectBaseName().kebabCase() + "-dependencies").append("pom.xml")
          );
    // @formatter:on
  }

  private Consumer<Seed4JModuleBuilder> slugBuilder(Seed4JModuleProperties properties) {
    String packagePath = properties.packagePath();
    String baseName = properties.projectBaseName().capitalized();
    Seed4JDestination slugDestination = toSrcMainJava().append(packagePath).append(SHARED).append("slug");

    // @formatter:off
    return builder -> builder
        .files()
          .add(SLUG_SOURCE.template(PACKAGE_INFO_JAVA), slugDestination.append(PACKAGE_INFO_JAVA))
          .nullMarkedJavaPackage(slugDestination.append(DOMAIN))
          .add(SLUG_SOURCE.append(DOMAIN).template("FeatureSlug.java"), slugDestination.append(DOMAIN).append(baseName + "FeatureSlug.java"))
          .add(SLUG_SOURCE.append(DOMAIN).template("ModuleSlug.java"), slugDestination.append(DOMAIN).append(baseName + "ModuleSlug.java"));
    // @formatter:on
  }

  private JavaDependency autoServiceAnnotationsDependency() {
    return javaDependency()
      .groupId(AUTO_SERVICE_GROUP)
      .artifactId("auto-service-annotations")
      .versionSlug(AUTO_SERVICE)
      .scope(JavaDependencyScope.PROVIDED)
      .build();
  }

  private JavaDependency seed4jApiDependency() {
    return javaDependency()
      .groupId(COM_SEED4J)
      .artifactId("seed4j-api")
      .versionSlug("seed4j-api")
      .scope(JavaDependencyScope.PROVIDED)
      .build();
  }

  private JavaDependency seed4jTestToolsDependency() {
    return javaDependency().groupId(COM_SEED4J).artifactId("seed4j-test").versionSlug(SEED4J).scope(JavaDependencyScope.TEST).build();
  }
}
