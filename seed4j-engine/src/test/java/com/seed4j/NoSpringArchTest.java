package com.seed4j;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

@UnitTest
class NoSpringArchTest {

  @Test
  void shouldNotDependOnSpring() {
    noClasses()
      .should()
      .dependOnClassesThat()
      .resideInAPackage("org.springframework..")
      .because("The engine runs in any Java application, with or without Spring")
      .check(new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS).importPackages("com.seed4j"));
  }
}
