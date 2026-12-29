package com.seed4j.modules;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

@UnitTest
class CoreModulesArchTest {

  private static final JavaClasses classes = new ClassFileImporter()
    .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
    .importPackages("com.seed4j.modules");

  // a module is a package providing module resources, with its sub packages; the other packages hold code shared by modules
  private static final Set<String> modules = classes
    .stream()
    .filter(javaClass -> javaClass.isAssignableTo(Seed4JModuleResourceProvider.class))
    .map(JavaClass::getPackageName)
    .collect(Collectors.toSet());

  private static final DescribedPredicate<JavaClass> inAModule = DescribedPredicate.describe("reside in a module", javaClass ->
    moduleOf(javaClass).isPresent()
  );

  @Test
  void shouldKeepEveryClassInModulesPackage() {
    classes()
      .should()
      .resideInAPackage("com.seed4j.modules..")
      .because("seed4j-core-modules has its own root package")
      .check(new ClassFileImporter().importPaths(Path.of("target", "classes"), Path.of("target", "test-classes")));
  }

  @Test
  void shouldNotDependOnOtherModules() {
    classes()
      .that(inAModule)
      .should(notDependOnAnotherModule())
      .because("A module can only depend on the code shared by modules, not on another module")
      .check(classes);
  }

  @Test
  void shouldNotExposeFactories() {
    classes()
      .that(inAModule)
      .and()
      .haveSimpleNameEndingWith("ModuleFactory")
      .should()
      .notBePublic()
      .because("A module is exposed by its resource providers, its factory is an implementation detail")
      .check(classes);
  }

  private static ArchCondition<JavaClass> notDependOnAnotherModule() {
    return new ArchCondition<>("not depend on another module") {
      @Override
      public void check(JavaClass javaClass, ConditionEvents events) {
        javaClass
          .getDirectDependenciesFromSelf()
          .stream()
          .filter(dependency -> isAnotherModule(javaClass, dependency))
          .forEach(dependency -> events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription())));
      }

      private boolean isAnotherModule(JavaClass javaClass, Dependency dependency) {
        Optional<String> target = moduleOf(dependency.getTargetClass());

        return target.isPresent() && !target.equals(moduleOf(javaClass));
      }
    };
  }

  private static Optional<String> moduleOf(JavaClass javaClass) {
    String packageName = javaClass.getPackageName();

    return modules
      .stream()
      .filter(module -> packageName.equals(module) || packageName.startsWith(module + "."))
      .max(Comparator.comparingInt(String::length));
  }
}
