package com.seed4j.modules.server.springboot.common.domain;

import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.modules.server.springboot.common.domain.SpringBootTestExtensions.integrationTestExtension;
import static com.seed4j.test.Seed4JModulesAssertions.ModuleFile;
import static com.seed4j.test.Seed4JModulesAssertions.assertThatModuleWithFiles;
import static com.seed4j.test.TestFileUtils.tmpDirForTest;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import org.junit.jupiter.api.Test;

@UnitTest
class SpringBootTestExtensionsTest {

  @Test
  void shouldAddExtensionToIntegrationTest() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(tmpDirForTest()).basePackage("com.seed4j.growth").build();

    Seed4JModule module = moduleBuilder(properties).with(integrationTestExtension(properties, "KafkaTestContainerExtension")).build();

    assertThatModuleWithFiles(
      module,
      new ModuleFile(
        "src/main/resources/generator/server/springboot/core/test/IntegrationTest.java.mustache",
        "src/test/java/com/seed4j/growth/IntegrationTest.java"
      )
    )
      .hasFile("src/test/java/com/seed4j/growth/IntegrationTest.java")
      .containing("import org.junit.jupiter.api.extension.ExtendWith;")
      .containing("@ExtendWith(KafkaTestContainerExtension.class)");
  }
}
