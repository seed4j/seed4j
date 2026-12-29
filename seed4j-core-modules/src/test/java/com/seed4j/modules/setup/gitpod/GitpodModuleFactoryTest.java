package com.seed4j.modules.setup.gitpod;

import static com.seed4j.test.Seed4JModulesAssertions.assertThatModule;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class GitpodModuleFactoryTest {

  private static final GitpodModuleFactory factory = new GitpodModuleFactory();

  @Test
  void shouldBuildModule() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest()).build();

    Seed4JModule module = factory.buildModule(properties);

    assertThatModule(module)
      .hasFile(".gitpod.yml")
      .containing(
        """
        port: 8080
        """
      )
      .and()
      .hasFiles(".gitpod.Dockerfile");
  }
}
