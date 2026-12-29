package com.seed4j.modules.typescript.optional;

import static com.seed4j.test.Seed4JModulesAssertions.assertThatModuleWithFiles;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class OptionalTypescriptModuleFactoryTest {

  private static final OptionalTypescriptModuleFactory factory = new OptionalTypescriptModuleFactory();

  @Test
  void shouldBuildModule() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest()).build();

    Seed4JModule module = factory.buildModule(properties);

    assertThatModuleWithFiles(module)
      .hasFile("src/main/webapp/app/common/domain/Optional.ts")
      .and()
      .hasFile("src/test/webapp/unit/common/domain/Optional.spec.ts");
  }
}
