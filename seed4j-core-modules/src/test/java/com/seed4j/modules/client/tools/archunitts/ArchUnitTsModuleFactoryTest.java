package com.seed4j.modules.client.tools.archunitts;

import static com.seed4j.test.Seed4JModulesAssertions.*;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class ArchUnitTsModuleFactoryTest {

  private static final ArchUnitTsModuleFactory factory = new ArchUnitTsModuleFactory();

  @Test
  void shouldBuildArchUnitTsModule() {
    String folder = TestFileUtils.tmpDirForTest();
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(folder).build();

    Seed4JModule module = factory.buildModule(properties);

    assertThatModuleWithFiles(module, packageJsonFile())
      .hasFile("package.json")
      .containing(nodeDependency("arch-unit-ts"))
      .and()
      .hasFiles("arch-unit-ts.json")
      .hasPrefixedFiles("src/main/webapp/app", "SharedKernel.ts", "BusinessContext.ts")
      .hasPrefixedFiles("src/main/webapp/app/home", "package-info.ts")
      .hasPrefixedFiles("src/main/webapp/app/shared", "package-info.ts")
      .hasPrefixedFiles("src/test/webapp/unit", "HexagonalArchTest.spec.ts");
  }
}
