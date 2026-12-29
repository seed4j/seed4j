package com.seed4j.modules.server.springboot.mvc.security.kipe;

import static com.seed4j.test.Seed4JModulesAssertions.*;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class KipeAuthorizationModuleFactoryTest {

  private static final KipeAuthorizationModuleFactory factory = new KipeAuthorizationModuleFactory();

  @Test
  void shouldBuildModule() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest())
      .basePackage("com.seed4j.growth")
      .projectBaseName("myapp")
      .build();

    Seed4JModule module = factory.buildModule(properties);

    assertThatModule(module)
      .hasFiles("documentation/kipe-authorization.md")
      .hasFiles("src/main/java/com/seed4j/growth/shared/kipe/package-info.java")
      .hasFiles("src/main/java/com/seed4j/growth/shared/kipe/application/MyappAuthorizations.java")
      .hasPrefixedFiles(
        "src/main/java/com/seed4j/growth/shared/kipe/domain",
        "Accesses.java",
        "Action.java",
        "Resource.java",
        "RolesAccesses.java"
      )
      .hasPrefixedFiles(
        "src/test/java/com/seed4j/growth/shared/kipe/application",
        "MyappAuthorizationsTest.java",
        "TestAuthentications.java"
      )
      .hasPrefixedFiles(
        "src/test/java/com/seed4j/growth/shared/kipe/domain",
        "RolesAccessesFixture.java",
        "RolesAccessesTest.java",
        "ActionTest.java"
      );
  }
}
