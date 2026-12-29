package com.seed4j.test;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

// rewriteRun asserts the result of the recipe: it fails when the migrated sources differ from the expected ones
@SuppressWarnings("java:S2699")
class UpgradeSeed4JTestTest implements RewriteTest {

  // the seed4j-api and seed4j-test 2.4 types used by the extensions tests, as they were
  private static final String[] SEED4J_2_4 = {
    """
    package com.seed4j.module.domain.properties;

    public class Seed4JModuleProperties {}
    """,
    """
    package com.seed4j.module.domain;

    public class Seed4JModule {}
    """,
    """
    package com.seed4j.module.domain;

    import com.seed4j.module.domain.properties.Seed4JModuleProperties;

    public final class Seed4JModulesFixture {

      public static Seed4JModuleProperties testModuleProperties() {
        return new Seed4JModuleProperties();
      }
    }
    """,
    """
    package com.seed4j.module.domain.resource;

    public class FakeSeed4JModuleServices {}
    """,
    """
    package com.seed4j;

    public final class TestFileUtils {

      public static String tmpDirForTest() {
        return "/tmp";
      }
    }
    """,
    """
    package com.seed4j.module.infrastructure.secondary;

    import com.seed4j.module.domain.Seed4JModule;

    public final class Seed4JModulesAssertions {

      public static Seed4JModuleAsserter assertThatModule(Seed4JModule module) {
        return new Seed4JModuleAsserter();
      }

      public static final class Seed4JModuleAsserter {}
    }
    """,
  };

  @Override
  public void defaults(RecipeSpec spec) {
    spec.recipeFromResources("com.seed4j.test.UpgradeSeed4JTest_3.0.0").parser(JavaParser.fromJavaVersion().dependsOn(SEED4J_2_4));
  }

  @Test
  void shouldMigrateTestToolsImports() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import com.seed4j.TestFileUtils;
        import com.seed4j.module.domain.Seed4JModulesFixture;
        import com.seed4j.module.domain.resource.FakeSeed4JModuleServices;

        class MyModuleFactoryTest {

          private final FakeSeed4JModuleServices services = new FakeSeed4JModuleServices();

          Object properties() {
            return TestFileUtils.tmpDirForTest() + Seed4JModulesFixture.testModuleProperties();
          }
        }
        """,
        """
        package com.example.mymodule;

        import com.seed4j.test.FakeSeed4JModuleServices;
        import com.seed4j.test.Seed4JModulesFixture;
        import com.seed4j.test.TestFileUtils;

        class MyModuleFactoryTest {

          private final FakeSeed4JModuleServices services = new FakeSeed4JModuleServices();

          Object properties() {
            return TestFileUtils.tmpDirForTest() + Seed4JModulesFixture.testModuleProperties();
          }
        }
        """
      )
    );
  }

  @Test
  void shouldReplaceStaticStarImportOfAssertionsByExplicitImports() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import static com.seed4j.module.infrastructure.secondary.Seed4JModulesAssertions.*;

        import com.seed4j.module.domain.Seed4JModule;

        class MyModuleFactoryTest {

          void shouldBuildModule(Seed4JModule module) {
            assertThatModule(module);
          }
        }
        """,
        """
        package com.example.mymodule;

        import com.seed4j.api.Seed4JModule;

        import static com.seed4j.test.Seed4JModulesAssertions.assertThatModule;

        class MyModuleFactoryTest {

          void shouldBuildModule(Seed4JModule module) {
            assertThatModule(module);
          }
        }
        """
      )
    );
  }

  @Test
  void shouldAlsoMigrateApiTypes() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import com.seed4j.module.domain.Seed4JModule;

        class MyModuleFactoryTest {

          Seed4JModule module;
        }
        """,
        """
        package com.example.mymodule;

        import com.seed4j.api.Seed4JModule;

        class MyModuleFactoryTest {

          Seed4JModule module;
        }
        """
      )
    );
  }
}
