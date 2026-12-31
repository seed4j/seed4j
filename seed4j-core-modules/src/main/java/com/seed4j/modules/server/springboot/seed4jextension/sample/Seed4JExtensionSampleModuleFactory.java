package com.seed4j.modules.server.springboot.seed4jextension.sample;

import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.javaDependency;
import static com.seed4j.api.Seed4JModule.lineBeforeText;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.path;
import static com.seed4j.api.Seed4JModule.to;
import static com.seed4j.api.Seed4JModule.toSrcMainJava;
import static com.seed4j.api.Seed4JModule.toSrcMainResources;
import static com.seed4j.api.Seed4JModule.toSrcTestJava;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JDestination;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.javadependency.JavaDependency;
import com.seed4j.api.javadependency.JavaDependencyScope;
import com.seed4j.api.properties.Seed4JModuleProperties;

class Seed4JExtensionSampleModuleFactory {

  private static final Seed4JSource SOURCE = from("server/springboot/seed4j-extension/sample");
  private static final String SAMPLE = "sample";

  // initial version only: the versions file then belongs to the extension, which updates it (Renovate, Dependabot)
  private static final String STARTUP_REPORT_INITIAL_VERSION = "0.2.0";
  private static final String STARTUP_REPORT_DEPENDENCY = """
        <dependency>
          <groupId>com.maciejwalkowiak.spring</groupId>
          <artifactId>spring-boot-startup-report</artifactId>
          <version>${spring-boot-startup-report.version}</version>
          <optional>true</optional>
        </dependency>\
  """;

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    String baseName = properties.projectBaseName().capitalized();
    String kebabBaseName = properties.projectBaseName().kebabCase();
    Seed4JDestination mainDestination = toSrcMainJava().append(properties.packagePath()).append(SAMPLE);
    Seed4JDestination testDestination = toSrcTestJava().append(properties.packagePath()).append(SAMPLE);

    // @formatter:off
    return moduleBuilder(properties)
      .context()
        .put("baseName", baseName)
        .put("baseNameKebabCased", kebabBaseName)
        .and()
      .javaDependencies()
        .addDependency(toolkitDependency())
        .addDependency(coreModulesTestDependency())
        .and()
      .files()
        .add(SOURCE.template("package-info.java"), mainDestination.append("package-info.java"))
        .add(SOURCE.template("SampleModuleFactory.java"), mainDestination.append(baseName + "SampleModuleFactory.java"))
        .add(SOURCE.template("SampleModuleResource.java"), mainDestination.append(baseName + "SampleModuleResource.java"))
        .add(SOURCE.template("SampleModuleFactoryTest.java"), testDestination.append(baseName + "SampleModuleFactoryTest.java"))
        .add(SOURCE.file("banner.txt"), toSrcMainResources().append("generator").append(kebabBaseName).append(SAMPLE).append("banner.txt"))
        .add(SOURCE.template("sample.feature"), to("src/test/features/sample.feature"))
        .and()
      .mandatoryReplacements()
        .in(path("src/main/java").append(properties.packagePath()).append("shared/slug/domain").append(baseName + "ModuleSlug.java"))
          .add(
            lineBeforeText("// e.g.: MY_MODULE("),
            properties.indentation().spaces() + "SAMPLE(\"" + kebabBaseName + "-sample\", Seed4JModuleRank.RANK_D),"
          )
          .and()
        .in(path("src/main/resources/generator").append(kebabBaseName + "-dependencies").append("pom.xml"))
          .add(lineBeforeText("</properties>"), "    <spring-boot-startup-report.version>" + STARTUP_REPORT_INITIAL_VERSION + "</spring-boot-startup-report.version>")
          .add(lineBeforeText("</dependencies>"), STARTUP_REPORT_DEPENDENCY)
          .and()
        .and()
      .build();
    // @formatter:on
  }

  // the tests of the extension apply the modules of seed4j-core-modules its modules depend on, with their versions
  private static JavaDependency coreModulesTestDependency() {
    return javaDependency()
      .groupId("com.seed4j")
      .artifactId("seed4j-core-modules")
      .versionSlug("seed4j")
      .scope(JavaDependencyScope.TEST)
      .build();
  }

  private static JavaDependency toolkitDependency() {
    return javaDependency().groupId("com.seed4j").artifactId("seed4j-core-modules").versionSlug("seed4j").classifier("toolkit").build();
  }
}
