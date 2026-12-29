package com.seed4j.modules.server.micronaut.dbmigration.flyway;

import static com.seed4j.test.Seed4JModulesAssertions.assertThatModuleWithFiles;
import static com.seed4j.test.Seed4JModulesAssertions.pomFile;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class MicronautFlywayModuleFactoryTest {

  private final MicronautFlywayModuleFactory factory = new MicronautFlywayModuleFactory();

  @Test
  void shouldBuildModule() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest())
      .basePackage("com.seed4j.growth")
      .projectBaseName("myapp")
      .build();

    Seed4JModule module = factory.buildModule(properties);

    assertThatModuleWithFiles(module, pomFile())
      .hasFile("src/main/resources/db/migration/.gitkeep")
      .and()
      .hasFile("pom.xml")
      .containing(
        """
              <groupId>io.micronaut.flyway</groupId>
              <artifactId>micronaut-flyway</artifactId>\
        """
      )
      .and()
      .hasFile("src/main/resources/application.yml")
      .containing("flyway:")
      .containing("datasources:")
      .containing("enabled: true");
  }
}
