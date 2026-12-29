package com.seed4j.modules.ci.renovate;

import static com.seed4j.test.Seed4JModulesAssertions.assertThatModuleWithFiles;
import static com.seed4j.test.Seed4JModulesAssertions.pomFile;
import static com.seed4j.test.Seed4JModulesAssertions.readmeFile;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class RenovateModuleFactoryTest {

  private final RenovateModuleFactory factory = new RenovateModuleFactory();

  @Test
  void shouldBuildModule() {
    Seed4JModule module = factory.buildModule(properties());

    assertThatModuleWithFiles(module, pomFile(), readmeFile())
      .hasFile("renovate.json")
      .containing("config:recommended")
      .containing("docker-compose");
  }

  private Seed4JModuleProperties properties() {
    return Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest())
      .basePackage("com.seed4j.growth")
      .projectBaseName("myapp")
      .build();
  }
}
