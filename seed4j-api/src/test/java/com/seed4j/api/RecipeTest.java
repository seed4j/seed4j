package com.seed4j.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.openrewrite.java.Assertions.java;
import static org.openrewrite.test.SourceSpecs.text;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

// rewriteRun asserts the result of the recipe: it fails when the migrated sources differ from the expected ones
@SuppressWarnings("java:S2699")
class RecipeTest implements RewriteTest {

  // the seed4j-api 2.4 types used by the extensions, as they were
  private static final String[] SEED4J_API_2_4 = {
    """
    package com.seed4j.module.domain.properties;

    public class Seed4JModuleProperties {}
    """,
    """
    package com.seed4j.module.domain;

    import com.seed4j.module.domain.properties.Seed4JModuleProperties;

    public class Seed4JModule {

      public static Seed4JModuleBuilder moduleBuilder(Seed4JModuleProperties properties) {
        return new Seed4JModuleBuilder();
      }

      public static class Seed4JModuleBuilder {

        public Seed4JModule build() {
          return new Seed4JModule();
        }
      }
    }
    """,
    """
    package com.seed4j.module.domain.landscape;

    public class Seed4JModuleDependency {}
    """,
    """
    package com.seed4j.shared.error.domain;

    public final class Assert {

      public static void notNull(String field, Object input) {}
    }
    """,
    """
    package com.seed4j.module.domain.nodejs;

    public record NodePackagesVersionSource(String source) {}
    """,
    """
    package com.seed4j.module.domain.nodejs;

    public enum Seed4JNodePackagesVersionSource {
      COMMON,
      VUE,
    }
    """,
    """
    package com.seed4j.module.domain.resource;

    public interface Seed4JModuleResourceProvider {}
    """,
  };

  @Override
  public void defaults(RecipeSpec spec) {
    spec.recipeFromResources("com.seed4j.api.UpgradeSeed4JApi_3.0.0").parser(JavaParser.fromJavaVersion().dependsOn(SEED4J_API_2_4));
  }

  @Test
  void shouldMigrateModuleFactoryImports() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import static com.seed4j.module.domain.Seed4JModule.moduleBuilder;

        import com.seed4j.module.domain.Seed4JModule;
        import com.seed4j.module.domain.Seed4JModule.Seed4JModuleBuilder;
        import com.seed4j.module.domain.properties.Seed4JModuleProperties;

        class MyModuleFactory {

          Seed4JModule buildModule(Seed4JModuleProperties properties) {
            Seed4JModuleBuilder builder = moduleBuilder(properties);

            return builder.build();
          }
        }
        """,
        """
        package com.example.mymodule;

        import com.seed4j.api.Seed4JModule;
        import com.seed4j.api.Seed4JModule.Seed4JModuleBuilder;
        import com.seed4j.api.properties.Seed4JModuleProperties;

        import static com.seed4j.api.Seed4JModule.moduleBuilder;

        class MyModuleFactory {

          Seed4JModule buildModule(Seed4JModuleProperties properties) {
            Seed4JModuleBuilder builder = moduleBuilder(properties);

            return builder.build();
          }
        }
        """
      )
    );
  }

  @Test
  void shouldReplaceStaticStarImportOfModuleByExplicitImports() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import static com.seed4j.module.domain.Seed4JModule.*;

        import com.seed4j.module.domain.Seed4JModule;
        import com.seed4j.module.domain.properties.Seed4JModuleProperties;

        class MyModuleFactory {

          Seed4JModule buildModule(Seed4JModuleProperties properties) {
            return moduleBuilder(properties).build();
          }
        }
        """,
        """
        package com.example.mymodule;

        import com.seed4j.api.Seed4JModule;
        import com.seed4j.api.properties.Seed4JModuleProperties;

        import static com.seed4j.api.Seed4JModule.moduleBuilder;

        class MyModuleFactory {

          Seed4JModule buildModule(Seed4JModuleProperties properties) {
            return moduleBuilder(properties).build();
          }
        }
        """
      )
    );
  }

  @Test
  void shouldKeepImportOfQualifiedNestedType() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import com.seed4j.module.domain.Seed4JModule;

        class MyModuleExtension {

          void extend(Seed4JModule.Seed4JModuleBuilder builder) {}
        }
        """,
        """
        package com.example.mymodule;

        import com.seed4j.api.Seed4JModule;

        class MyModuleExtension {

          void extend(Seed4JModule.Seed4JModuleBuilder builder) {}
        }
        """
      )
    );
  }

  @Test
  void shouldMigrateLandscapeAndErrorPackages() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import com.seed4j.module.domain.landscape.Seed4JModuleDependency;
        import com.seed4j.shared.error.domain.Assert;

        class MyDependencies {

          void check(Seed4JModuleDependency dependency) {
            Assert.notNull("dependency", dependency);
          }
        }
        """,
        """
        package com.example.mymodule;

        import com.seed4j.api.error.Assert;
        import com.seed4j.api.moduledependency.Seed4JModuleDependency;

        class MyDependencies {

          void check(Seed4JModuleDependency dependency) {
            Assert.notNull("dependency", dependency);
          }
        }
        """
      )
    );
  }

  @Test
  void shouldUseCommonNodePackagesSource() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import com.seed4j.module.domain.nodejs.Seed4JNodePackagesVersionSource;

        class MySources {

          Object common() {
            return Seed4JNodePackagesVersionSource.COMMON;
          }
        }
        """,
        """
        package com.example.mymodule;

        import com.seed4j.api.nodejs.NodePackagesVersionSource;

        class MySources {

          Object common() {
            return NodePackagesVersionSource.COMMON;
          }
        }
        """
      )
    );
  }

  @Test
  void shouldMigrateServiceFiles() {
    rewriteRun(
      spec -> spec.expectedCyclesThatMakeChanges(1),
      text("com.example.mymodule.MyModuleResource", spec ->
        spec
          .path("src/main/resources/META-INF/services/com.seed4j.module.domain.resource.Seed4JModuleResourceProvider")
          .afterRecipe(file ->
            assertThat(file.getSourcePath()).isEqualTo(
              Path.of("src/main/resources/META-INF/services/com.seed4j.api.resource.Seed4JModuleResourceProvider")
            )
          )
      )
    );
  }
}
