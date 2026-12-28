package com.seed4j.generator.server.springboot.seed4jextension;

import static com.seed4j.generator.server.springboot.common.domain.SpringBootProperties.SPRING_MAIN;
import static com.seed4j.generator.server.springboot.common.domain.SpringBootProperties.SPRING_TEST;
import static com.seed4j.generator.server.springboot.cucumbercommon.domain.CucumbersModules.cucumberModuleBuilder;
import static com.seed4j.module.domain.Seed4JModule.Seed4JModuleBuilder;
import static com.seed4j.module.domain.Seed4JModule.artifactId;
import static com.seed4j.module.domain.Seed4JModule.comment;
import static com.seed4j.module.domain.Seed4JModule.documentationTitle;
import static com.seed4j.module.domain.Seed4JModule.from;
import static com.seed4j.module.domain.Seed4JModule.groupId;
import static com.seed4j.module.domain.Seed4JModule.javaAnnotationProcessor;
import static com.seed4j.module.domain.Seed4JModule.javaDependency;
import static com.seed4j.module.domain.Seed4JModule.lineBeforeText;
import static com.seed4j.module.domain.Seed4JModule.path;
import static com.seed4j.module.domain.Seed4JModule.propertyKey;
import static com.seed4j.module.domain.Seed4JModule.propertyValue;
import static com.seed4j.module.domain.Seed4JModule.text;
import static com.seed4j.module.domain.Seed4JModule.to;
import static com.seed4j.module.domain.Seed4JModule.toSrcMainJava;
import static com.seed4j.module.domain.Seed4JModule.toSrcMainResources;
import static com.seed4j.module.domain.Seed4JModule.toSrcTestJava;
import static com.seed4j.module.domain.Seed4JModule.versionSlug;

import com.seed4j.module.domain.Seed4JModule;
import com.seed4j.module.domain.Seed4JProjectFilePath;
import com.seed4j.module.domain.file.Seed4JDestination;
import com.seed4j.module.domain.file.Seed4JSource;
import com.seed4j.module.domain.javadependency.JavaDependency;
import com.seed4j.module.domain.javadependency.JavaDependency.JavaDependencyOptionalValueBuilder;
import com.seed4j.module.domain.javadependency.JavaDependencyScope;
import com.seed4j.module.domain.javadependency.JavaDependencyType;
import com.seed4j.module.domain.javaproperties.PropertyKey;
import com.seed4j.module.domain.properties.Seed4JModuleProperties;
import com.seed4j.shared.error.domain.Assert;
import java.util.function.Consumer;

class Seed4JExtensionModuleFactory {

  private static final String SEED4J = "seed4j";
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

  private static final String SRC_MAIN_JAVA = "src/main/java";
  private static final String SRC_TEST_JAVA = "src/test/java";

  private static final PropertyKey SERVER_PORT_KEY = propertyKey("server.port");
  private static final PropertyKey JACKSON_INCLUSION_KEY = propertyKey("spring.jackson.default-property-inclusion");

  private static final PropertyKey HIDDEN_SLUGS_PROPERTY_KEY = propertyKey("seed4j.hidden-resources.slugs");
  private static final PropertyKey BEAN_DEFINITION_OVERRIDING_PROPERTY_KEY = propertyKey("spring.main.allow-bean-definition-overriding");
  private static final String PACKAGE_INFO_JAVA = "package-info.java";
  private static final String CUCUMBER_REST_CLIENT_JAVA = "CucumberRestClient.java";

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return cucumberModuleBuilder(properties)
      .context()
        .put("baseName", properties.projectBaseName().capitalized())
        .and()
      .documentation(documentationTitle("Module creation"), SOURCE.template("module-creation.md"))
      .javaDependencies()
        .addDependency(seed4jDependency())
        .addDependency(seed4jTestDependency())
        .addDependency(seed4jTestToolsDependency())
        .addDependency(autoServiceAnnotationsDependency())
        .addTestDependency(groupId("com.approvaltests"), artifactId("approvaltests"), versionSlug("approvaltests"))
      .and()
      .javaCompiler()
        .addAnnotationProcessor(javaAnnotationProcessor().groupId(AUTO_SERVICE_GROUP).artifactId("auto-service").versionSlug(AUTO_SERVICE).build())
        .and()
      .mandatoryReplacements()
        .in(mainClassFile(properties))
          .add(text("@SpringBootApplication"), springBootApplicationWithSeed4J(properties))
          .add(lineBeforeText("import org.springframework.boot.SpringApplication;"), "import com.seed4j.Seed4JApp;")
        .and()
      .and()
      .applicationProperties(SPRING_MAIN)
        .set(SERVER_PORT_KEY, propertyValue(properties.serverPort().get()))
        .set(JACKSON_INCLUSION_KEY, propertyValue("non_null"))
        .comment(HIDDEN_SLUGS_PROPERTY_KEY, comment("Disable the modules and its dependencies by slugs"))
        .set(HIDDEN_SLUGS_PROPERTY_KEY, propertyValue("seed4j-extension"))
        .and()
      .applicationProperties(SPRING_TEST)
        .set(SERVER_PORT_KEY, propertyValue(0))
        .set(BEAN_DEFINITION_OVERRIDING_PROPERTY_KEY, propertyValue(true))
        .and()
      .files()
        .batch(SOURCE.append("tests-ci"),to("tests-ci"))
          .addExecutableTemplate("generate.sh")
          .addTemplate("modulePayload.json")
          .addExecutableTemplate("start.sh")
          .addExecutable("stop.sh")
          .and()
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
      .documentation(documentationTitle("Cucumber"), CUCUMBER_SOURCE.template("cucumber.md"))
      .files()
        .nullMarkedJavaPackage(cucumberDestination)
        .nullMarkedJavaPackage(cucumberDestination.append("rest"))
        .batch(TEST_SOURCE, cucumberDestination)
          .addTemplate("CucumberTest.java")
          .addTemplate("CucumberConfiguration.java")
        .and()
        .add(CUCUMBER_SOURCE.append("rest").template(CUCUMBER_REST_CLIENT_JAVA), cucumberDestination.append("rest").append(CUCUMBER_REST_CLIENT_JAVA))
        .add(CUCUMBER_SOURCE.file("gitkeep"), to("src/test/features/.gitkeep"))
        .and()
      .mandatoryReplacements()
        .in(cucumberRestClient(properties))
        .add(lineBeforeText("import org.springframework.http.client.ClientHttpRequestInterceptor;"), "import com.seed4j.cucumber.rest.CucumberRestTestContext;");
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

  private JavaDependency seed4jDependency() {
    return seed4jDependencyBuilder().build();
  }

  private JavaDependency seed4jTestDependency() {
    return seed4jDependencyBuilder().classifier("tests").scope(JavaDependencyScope.TEST).type(JavaDependencyType.TEST_JAR).build();
  }

  private JavaDependency seed4jTestToolsDependency() {
    return javaDependency().groupId("com.seed4j").artifactId("seed4j-test").versionSlug(SEED4J).scope(JavaDependencyScope.TEST).build();
  }

  private JavaDependencyOptionalValueBuilder seed4jDependencyBuilder() {
    return javaDependency().groupId("com.seed4j").artifactId(SEED4J).versionSlug(SEED4J);
  }

  private String springBootApplicationWithSeed4J(Seed4JModuleProperties properties) {
    return "@SpringBootApplication(scanBasePackageClasses = { Seed4JApp.class, " + mainClassName(properties) + ".class })";
  }

  private Seed4JProjectFilePath cucumberRestClient(Seed4JModuleProperties properties) {
    return path(SRC_TEST_JAVA).append(properties.packagePath()).append("cucumber").append("rest").append(CUCUMBER_REST_CLIENT_JAVA);
  }

  private Seed4JProjectFilePath mainClassFile(Seed4JModuleProperties properties) {
    return path(SRC_MAIN_JAVA)
      .append(properties.packagePath())
      .append(mainClassName(properties) + ".java");
  }

  private String mainClassName(Seed4JModuleProperties properties) {
    return properties.projectBaseName().capitalized() + "App";
  }
}
