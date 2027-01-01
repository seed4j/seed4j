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

      public static final String LINE_BREAK = "\n";

      public static Seed4JModuleBuilder moduleBuilder(Seed4JModuleProperties properties) {
        return new Seed4JModuleBuilder();
      }

      public static DocumentationTitle documentationTitle(String title) {
        return new DocumentationTitle(title);
      }

      public static class Seed4JModuleBuilder {

        public Seed4JModuleBuilder apply(java.util.function.Consumer<Seed4JModuleBuilder> customizer) {
          return this;
        }

        public Seed4JModule build() {
          return new Seed4JModule();
        }
      }
    }
    """,
    """
    package com.seed4j.module.domain;

    public record DocumentationTitle(String title) {}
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
    """
    package com.seed4j.shared.error.domain;

    public interface ErrorKey {
      String get();
    }
    """,
    """
    package com.seed4j.shared.error.domain;

    public enum ErrorStatus {
      INTERNAL_SERVER_ERROR,
      BAD_REQUEST,
    }
    """,
    """
    package com.seed4j.shared.error.domain;

    public class GeneratorException extends RuntimeException {

      protected GeneratorException(GeneratorExceptionBuilder builder) {}

      public static GeneratorExceptionBuilder internalServerError(ErrorKey key) {
        return new GeneratorExceptionBuilder();
      }

      public static GeneratorExceptionBuilder badRequest(ErrorKey key) {
        return new GeneratorExceptionBuilder();
      }

      public static GeneratorExceptionBuilder builder(ErrorKey key) {
        return new GeneratorExceptionBuilder();
      }

      public ErrorStatus status() {
        return ErrorStatus.BAD_REQUEST;
      }

      public static final class GeneratorExceptionBuilder {

        public GeneratorExceptionBuilder status(ErrorStatus status) {
          return this;
        }

        public GeneratorException build() {
          return new GeneratorException(this);
        }
      }
    }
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
  void shouldReplaceDeprecatedApplyByWith() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import static com.seed4j.module.domain.Seed4JModule.moduleBuilder;

        import com.seed4j.module.domain.Seed4JModule;
        import com.seed4j.module.domain.properties.Seed4JModuleProperties;
        import java.util.function.Function;

        class MyModuleFactory {

          private static final Function<Integer, Integer> DOUBLE = value -> value * 2;

          Seed4JModule buildModule(Seed4JModuleProperties properties) {
            DOUBLE.apply(1);

            return moduleBuilder(properties).apply(builder -> {}).build();
          }
        }
        """,
        """
        package com.example.mymodule;

        import com.seed4j.api.Seed4JModule;
        import com.seed4j.api.properties.Seed4JModuleProperties;

        import java.util.function.Function;

        import static com.seed4j.api.Seed4JModule.moduleBuilder;

        class MyModuleFactory {

          private static final Function<Integer, Integer> DOUBLE = value -> value * 2;

          Seed4JModule buildModule(Seed4JModuleProperties properties) {
            DOUBLE.apply(1);

            return moduleBuilder(properties).with(builder -> {}).build();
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
  void shouldMigrateGeneratorExceptionAndErrorStatus() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import com.seed4j.shared.error.domain.ErrorKey;
        import com.seed4j.shared.error.domain.ErrorStatus;
        import com.seed4j.shared.error.domain.GeneratorException;

        class MyException extends GeneratorException {

          MyException(ErrorKey key) {
            super(badRequest(key));
          }

          static GeneratorException technicalOne(ErrorKey key) {
            return internalServerError(key).build();
          }

          static GeneratorException explicitOne(ErrorKey key) {
            return builder(key).status(ErrorStatus.BAD_REQUEST).build();
          }

          static GeneratorException.GeneratorExceptionBuilder userInputBuilder(ErrorKey key) {
            return badRequest(key);
          }

          boolean isTechnical() {
            return status() == ErrorStatus.INTERNAL_SERVER_ERROR;
          }
        }
        """,
        """
        package com.example.mymodule;

        import com.seed4j.api.error.ErrorCause;
        import com.seed4j.api.error.ErrorKey;
        import com.seed4j.api.error.Seed4JException;

        class MyException extends Seed4JException {

          MyException(ErrorKey key) {
            super(userInput(key));
          }

          static Seed4JException technicalOne(ErrorKey key) {
            return technical(key).build();
          }

          static Seed4JException explicitOne(ErrorKey key) {
            return builder(key).errorCause(ErrorCause.USER_INPUT).build();
          }

          static Seed4JException.Seed4JExceptionBuilder userInputBuilder(ErrorKey key) {
            return userInput(key);
          }

          boolean isTechnical() {
            return errorCause() == ErrorCause.TECHNICAL;
          }
        }
        """
      )
    );
  }

  @Test
  void shouldMigrateExceptionBuilderImportedAloneAndStaticImports() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import static com.seed4j.shared.error.domain.GeneratorException.badRequest;

        import com.seed4j.shared.error.domain.ErrorKey;
        import com.seed4j.shared.error.domain.GeneratorException.GeneratorExceptionBuilder;

        class MyErrors {

          GeneratorExceptionBuilder invalid(ErrorKey key) {
            return badRequest(key);
          }
        }
        """,
        """
        package com.example.mymodule;

        import static com.seed4j.api.error.Seed4JException.userInput;

        import com.seed4j.api.error.ErrorKey;
        import com.seed4j.api.error.Seed4JException;

        class MyErrors {

          Seed4JException.Seed4JExceptionBuilder invalid(ErrorKey key) {
            return userInput(key);
          }
        }
        """
      )
    );
  }

  @Test
  void shouldQualifyNestedTypeImportedAlone() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import com.seed4j.module.domain.Seed4JModule.Seed4JModuleBuilder;

        class MyModuleExtension {

          void extend(Seed4JModuleBuilder builder) {}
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
  void shouldMigrateExplicitStaticImportOfConstant() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import static com.seed4j.module.domain.Seed4JModule.LINE_BREAK;

        class MyText {

          String lines() {
            return "first" + LINE_BREAK + "second";
          }
        }
        """,
        """
        package com.example.mymodule;

        import static com.seed4j.api.Seed4JModule.LINE_BREAK;

        class MyText {

          String lines() {
            return "first" + LINE_BREAK + "second";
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
  void shouldMoveReadmeShortcutsToToolkit() {
    rewriteRun(
      java(
        """
        package com.example.mymodule;

        import static com.seed4j.module.domain.Seed4JModule.documentationTitle;

        import com.seed4j.module.domain.DocumentationTitle;

        class MyDocumentation {

          DocumentationTitle title() {
            return documentationTitle("My doc");
          }
        }
        """,
        """
        package com.example.mymodule;

        import com.seed4j.modules.shared.readme.DocumentationTitle;

        import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;

        class MyDocumentation {

          DocumentationTitle title() {
            return documentationTitle("My doc");
          }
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
