package com.seed4j;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

@UnitTest
class MimaArchTest {

  @Test
  void shouldUseMimaOnlyToResolveSources() {
    noClasses()
      .that()
      .resideOutsideOfPackage("com.seed4j.engine.sourcesresolution..")
      .should()
      .dependOnClassesThat()
      .resideInAnyPackage("eu.maveniverse..", "org.eclipse.aether..")
      .because("MIMA is loaded only to resolve the sources declared by coordinate, behind the port of sourcesresolution")
      .check(new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS).importPackages("com.seed4j"));
  }
}
