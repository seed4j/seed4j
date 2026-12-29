package com.seed4j.modules.server.springboot.mvc.security.kipe;

import static com.seed4j.test.Seed4JModulesAssertions.*;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class KipeExpressionModuleFactoryTest {

  private static final KipeExpressionModuleFactory factory = new KipeExpressionModuleFactory();

  @Test
  void shouldBuildModule() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest())
      .basePackage("com.seed4j.growth")
      .projectBaseName("myapp")
      .build();

    Seed4JModule module = factory.buildModule(properties);

    assertThatModule(module)
      .hasFiles("documentation/kipe-expression.md")
      .hasFiles("src/main/java/com/seed4j/growth/shared/kipe/package-info.java")
      .hasPrefixedFiles(
        "src/main/java/com/seed4j/growth/shared/kipe/application",
        "AccessChecker.java",
        "AccessContext.java",
        "AccessContextFactory.java",
        "AccessEvaluator.java",
        "ElementAccessContext.java",
        "KipeConfiguration.java",
        "KipeMethodSecurityExpressionHandler.java",
        "KipeMethodSecurityExpressionRoot.java",
        "NullElementAccessContext.java",
        "ObjectAccessChecker.java"
      )
      .hasPrefixedFiles(
        "src/test/java/com/seed4j/growth/shared/kipe/application",
        "AccessCheckerIT.java",
        "AccessContextFactoryTest.java",
        "AccessEvaluatorTest.java",
        "KipeApplicationService.java",
        "KipeDummyAccessChecker.java",
        "KipeIT.java",
        "ObjectAccessCheckerTest.java"
      )
      .hasPrefixedFiles("src/test/java/com/seed4j/growth/shared/kipe/domain", "KipeDummy.java", "KipeDummyChild.java");
  }
}
