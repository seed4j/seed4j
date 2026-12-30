package com.seed4j.modules.server.springboot.common.domain;

import static com.seed4j.api.Seed4JModule.lineBeforeText;
import static com.seed4j.api.Seed4JModule.path;

import com.seed4j.api.Seed4JModule.Seed4JModuleBuilder;
import com.seed4j.api.error.Assert;
import com.seed4j.api.properties.Seed4JModuleProperties;
import java.util.function.Consumer;

public final class SpringBootTestExtensions {

  private SpringBootTestExtensions() {}

  /**
   * Register a JUnit extension on the {@code IntegrationTest} annotation of the project, which every Spring Boot
   * integration test carries.
   */
  public static Consumer<Seed4JModuleBuilder> integrationTestExtension(Seed4JModuleProperties properties, String extensionClass) {
    Assert.notNull("properties", properties);
    Assert.notBlank("extensionClass", extensionClass);

    return builder ->
      builder
        .mandatoryReplacements()
        .in(path("src/test/java").append(properties.packagePath()).append("IntegrationTest.java"))
        .add(
          lineBeforeText("import org.springframework.boot.test.context.SpringBootTest;"),
          "import org.junit.jupiter.api.extension.ExtendWith;"
        )
        .add(lineBeforeText("public @interface"), "@ExtendWith(" + extensionClass + ".class)");
  }
}
