package com.seed4j.api.file;

import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.toSrcMainJava;
import static com.seed4j.engine.apply.Seed4JModulesAssertions.assertThatModule;
import static com.seed4j.engine.apply.Seed4JModulesFixture.testModuleProperties;

import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModule;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JModuleFilesTest {

  @Test
  void shouldAddNullMarkedPackageInfo() {
    Seed4JModule module = moduleBuilder(testModuleProperties())
      .files()
      .nullMarkedJavaPackage(toSrcMainJava().append("com/test/myapp/shared/error/domain"))
      .and()
      .build();

    assertThatModule(module)
      .hasFile("src/main/java/com/test/myapp/shared/error/domain/package-info.java")
      .containing(
        """
        @org.jspecify.annotations.NullMarked
        package com.test.myapp.shared.error.domain;
        """
      );
  }
}
