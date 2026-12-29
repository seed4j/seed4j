package com.seed4j.modules.client.tools.cypressmergecoverage;

import static com.seed4j.test.Seed4JModulesAssertions.assertThatModuleWithFiles;
import static com.seed4j.test.Seed4JModulesAssertions.cypressTestConfigFile;
import static com.seed4j.test.Seed4JModulesAssertions.eslintConfigFile;
import static com.seed4j.test.Seed4JModulesAssertions.nodeDependency;
import static com.seed4j.test.Seed4JModulesAssertions.nodeScript;
import static com.seed4j.test.Seed4JModulesAssertions.packageJsonFile;
import static com.seed4j.test.Seed4JModulesAssertions.pomFile;
import static com.seed4j.test.Seed4JModulesAssertions.tsConfigFile;
import static com.seed4j.test.Seed4JModulesAssertions.viteConfigFile;
import static com.seed4j.test.Seed4JModulesAssertions.vitestConfigFile;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class CypressMergeCoverageModuleFactoryTest {

  private final CypressMergeCoverageModuleFactory factory = new CypressMergeCoverageModuleFactory();

  @Test
  void shouldBuildCypressMergeCoverageModule() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest())
      .projectBaseName("growth")
      .basePackage("com.seed4j.growth")
      .build();

    Seed4JModule module = factory.buildCypressMergeCoverage(properties);

    assertThatModuleWithFiles(
      module,
      packageJsonFile(),
      tsConfigFile(),
      vitestConfigFile(),
      viteConfigFile(),
      eslintConfigFile(),
      pomFile(),
      cypressTestConfigFile()
    )
      .hasFile("package.json")
      .containing(nodeDependency("@cypress/code-coverage"))
      .containing(nodeDependency("cpy-cli"))
      .containing(nodeDependency("rimraf"))
      .containing(nodeDependency("vite-plugin-istanbul"))
      .containing(nodeDependency("nyc"))
      .containing(nodeScript("test:coverage:check"))
      .containing(nodeScript("test:coverage:clean"))
      .containing(nodeScript("test:coverage:copy:unit"))
      .containing(nodeScript("test:coverage:copy:component"))
      .containing(nodeScript("test:coverage:merge"))
      .containing(nodeScript("test:coverage:report"))
      .and()
      .hasFile("vite.config.ts")
      .matchingSavedSnapshot()
      .and()
      .hasFile("vitest.config.ts")
      .matchingSavedSnapshot()
      .and()
      .hasFile(".nycrc.json")
      .and()
      .hasFile("src/test/webapp/component/cypress-config.ts")
      .matchingSavedSnapshot()
      .and()
      .hasFile("src/test/webapp/component/.nycrc.json")
      .and()
      .hasFile("src/test/webapp/component/support/component-tests.ts");
  }
}
