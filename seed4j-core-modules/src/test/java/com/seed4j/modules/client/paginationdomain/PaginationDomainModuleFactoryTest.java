package com.seed4j.modules.client.paginationdomain;

import static com.seed4j.test.Seed4JModulesAssertions.*;
import static com.seed4j.test.Seed4JModulesFixture.*;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class PaginationDomainModuleFactoryTest {

  private static final TSPaginationDomainModuleFactory factory = new TSPaginationDomainModuleFactory();

  @Test
  void shouldBuildModule() {
    Seed4JModuleProperties properties = propertiesBuilder(TestFileUtils.tmpDirForTest()).build();

    Seed4JModule module = factory.buildModule(properties);

    assertThatModuleWithFiles(module, packageJsonFile()).hasPrefixedFiles(
      "src/main/webapp/app/shared/pagination/domain",
      "Page.ts",
      "DisplayedOnPage.ts"
    );
  }
}
