package com.seed4j.modules.client.hexagonaldocumentation;

import static com.seed4j.test.Seed4JModulesAssertions.*;
import static com.seed4j.test.Seed4JModulesFixture.*;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class FrontHexagonalDocumentationModuleFactoryTest {

  private static final FrontHexagonalDocumentationModuleFactory factory = new FrontHexagonalDocumentationModuleFactory();

  @Test
  void shouldBuildModule() {
    Seed4JModuleProperties properties = propertiesBuilder(TestFileUtils.tmpDirForTest()).build();

    Seed4JModule module = factory.buildModule(properties);

    assertThatModule(module).hasFile("documentation/front-hexagonal-architecture.md");
  }
}
