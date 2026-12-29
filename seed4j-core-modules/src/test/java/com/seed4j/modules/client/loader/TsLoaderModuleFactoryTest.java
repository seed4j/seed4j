package com.seed4j.modules.client.loader;

import static com.seed4j.test.Seed4JModulesAssertions.*;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class TsLoaderModuleFactoryTest {

  private static TsLoaderModuleFactory factory = new TsLoaderModuleFactory();

  @Test
  void shouldBuildModule() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest()).build();

    Seed4JModule module = factory.buildModule(properties);

    assertThatModuleWithFiles(module, packageJsonFile())
      .hasFile("src/main/webapp/app/shared/loader/infrastructure/primary/Loader.ts")
      .and()
      .hasFile("src/test/webapp/unit/shared/loader/infrastructure/primary/Loader.spec.ts");
  }
}
