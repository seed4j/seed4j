package com.seed4j.server;

import static org.assertj.core.api.Assertions.assertThat;
import static org.openrewrite.java.Assertions.java;
import static org.openrewrite.xml.Assertions.xml;

import org.junit.jupiter.api.Test;
import org.openrewrite.Recipe;
import org.openrewrite.config.Environment;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

// rewriteRun asserts the result of the recipe: it fails when the migrated sources differ from the expected ones
@UnitTest
@SuppressWarnings("java:S2699")
class UpgradeSeed4JTest implements RewriteTest {

  private static final Environment RECIPES = Environment.builder().scanRuntimeClasspath().build();

  // the 2.4 types used by the extensions, as they were
  private static final String[] SEED4J_2_4 = {
    """
    package org.springframework.boot.autoconfigure;

    public @interface SpringBootApplication {
      Class<?>[] scanBasePackageClasses() default {};
    }
    """,
    """
    package com.seed4j;

    public class Seed4JApp {}
    """,
    """
    package com.seed4j;

    public @interface UnitTest {}
    """,
    """
    package com.seed4j.cucumber.rest;

    public final class CucumberRestTestContext {

      public static void reset() {}
    }
    """,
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
    package com.seed4j.module.infrastructure.secondary;

    import com.seed4j.module.domain.Seed4JModule;

    public final class Seed4JModulesAssertions {

      public static Seed4JModuleAsserter assertThatModule(Seed4JModule module) {
        return new Seed4JModuleAsserter();
      }

      public static final class Seed4JModuleAsserter {}
    }
    """,
    """
    package com.seed4j.shared.slug.domain;

    public enum Seed4JCoreModuleSlug {
      SPRING_BOOT,
    }
    """,
  };

  @Override
  public void defaults(RecipeSpec spec) {
    // the whole aggregate also needs rewrite-spring for the 1.x recipes: the 3.0 recipes are tested in the order of the aggregate
    spec
      .recipe(RECIPES.activateRecipes("com.seed4j.test.UpgradeSeed4JTest_3.0.0", "com.seed4j.server.UpgradeSeed4JServer_3.0.0"))
      .parser(JavaParser.fromJavaVersion().dependsOn(SEED4J_2_4));
  }

  @Test
  void shouldLoadAggregate() {
    Recipe aggregate = RECIPES.activateRecipes("com.seed4j.UpgradeSeed4J");

    assertThat(aggregate.getRecipeList())
      .extracting(Recipe::getName)
      .endsWith("com.seed4j.test.UpgradeSeed4JTest_3.0.0", "com.seed4j.server.UpgradeSeed4JServer_3.0.0");
  }

  @Test
  void shouldMigrateExtensionApplication() {
    rewriteRun(
      java(
        """
        package com.growth;

        import com.seed4j.Seed4JApp;
        import org.springframework.boot.autoconfigure.SpringBootApplication;

        @SpringBootApplication(scanBasePackageClasses = { Seed4JApp.class, GrowthApp.class })
        public class GrowthApp {}
        """,
        """
        package com.growth;

        import com.seed4j.server.Seed4JApp;
        import org.springframework.boot.autoconfigure.SpringBootApplication;

        @SpringBootApplication(scanBasePackageClasses = { Seed4JApp.class, GrowthApp.class })
        public class GrowthApp {}
        """
      )
    );
  }

  @Test
  void shouldMigrateExtensionCucumber() {
    rewriteRun(
      java(
        """
        package com.growth.cucumber;

        import com.seed4j.cucumber.rest.CucumberRestTestContext;

        public class CucumberConfiguration {

          public void resetTestContext() {
            CucumberRestTestContext.reset();
          }
        }
        """,
        """
        package com.growth.cucumber;

        import com.seed4j.server.cucumber.rest.CucumberRestTestContext;

        public class CucumberConfiguration {

          public void resetTestContext() {
            CucumberRestTestContext.reset();
          }
        }
        """
      ),
      java(
        """
        package com.growth.cucumber;

        public class CucumberTest {

          private static final String GLUE = "com.growth, com.seed4j.module.infrastructure.primary, com.seed4j.project.infrastructure.primary";
        }
        """,
        """
        package com.growth.cucumber;

        public class CucumberTest {

          private static final String GLUE = "com.growth, com.seed4j.test.cucumber";
        }
        """
      )
    );
  }

  @Test
  void shouldMigrateExtensionModuleTest() {
    rewriteRun(
      java(
        """
        package com.growth.mymodule;

        import static com.seed4j.module.infrastructure.secondary.Seed4JModulesAssertions.*;

        import com.seed4j.UnitTest;
        import com.seed4j.module.domain.Seed4JModule;
        import com.seed4j.module.domain.Seed4JModulesFixture;

        @UnitTest
        class MyModuleFactoryTest {

          void shouldBuildModule(Seed4JModule module) {
            Seed4JModulesFixture.testModuleProperties();
            assertThatModule(module);
          }
        }
        """,
        """
        package com.growth.mymodule;

        import com.seed4j.api.Seed4JModule;
        import com.seed4j.server.UnitTest;
        import com.seed4j.test.Seed4JModulesFixture;

        import static com.seed4j.test.Seed4JModulesAssertions.assertThatModule;

        @UnitTest
        class MyModuleFactoryTest {

          void shouldBuildModule(Seed4JModule module) {
            Seed4JModulesFixture.testModuleProperties();
            assertThatModule(module);
          }
        }
        """
      )
    );
  }

  @Test
  void shouldMigrateCoreModulesTypes() {
    rewriteRun(
      java(
        """
        package com.growth.mymodule;

        import com.seed4j.shared.slug.domain.Seed4JCoreModuleSlug;

        class MyModuleResource {

          Seed4JCoreModuleSlug dependency() {
            return Seed4JCoreModuleSlug.SPRING_BOOT;
          }
        }
        """,
        """
        package com.growth.mymodule;

        import com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug;

        class MyModuleResource {

          Seed4JCoreModuleSlug dependency() {
            return Seed4JCoreModuleSlug.SPRING_BOOT;
          }
        }
        """
      )
    );
  }

  @Test
  void shouldMigrateServerDependency() {
    rewriteRun(
      xml(
        """
        <project>
          <modelVersion>4.0.0</modelVersion>
          <groupId>com.growth</groupId>
          <artifactId>growth</artifactId>
          <version>1.0.0</version>
          <dependencies>
            <dependency>
              <groupId>com.seed4j</groupId>
              <artifactId>seed4j</artifactId>
              <version>2.4.0</version>
            </dependency>
            <dependency>
              <groupId>com.seed4j</groupId>
              <artifactId>seed4j</artifactId>
              <version>2.4.0</version>
              <type>test-jar</type>
              <classifier>tests</classifier>
              <scope>test</scope>
            </dependency>
          </dependencies>
        </project>
        """,
        """
        <project>
          <modelVersion>4.0.0</modelVersion>
          <groupId>com.growth</groupId>
          <artifactId>growth</artifactId>
          <version>1.0.0</version>
          <dependencies>
            <dependency>
              <groupId>com.seed4j</groupId>
              <artifactId>seed4j-server</artifactId>
              <version>2.4.0</version>
            </dependency>
            <dependency>
              <groupId>com.seed4j</groupId>
              <artifactId>seed4j-server</artifactId>
              <version>2.4.0</version>
              <type>test-jar</type>
              <classifier>tests</classifier>
              <scope>test</scope>
            </dependency>
          </dependencies>
        </project>
        """,
        source -> source.path("pom.xml")
      )
    );
  }
}
