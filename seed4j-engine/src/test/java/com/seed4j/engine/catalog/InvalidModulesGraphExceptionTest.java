package com.seed4j.engine.catalog;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.ErrorCause;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

@UnitTest
class InvalidModulesGraphExceptionTest {

  @Test
  void shouldGetDuplicatedSlugExceptionInformation() {
    InvalidModulesGraphException exception = InvalidModulesGraphException.duplicatedSlug("duplicated-slug");

    assertThat(exception.getMessage()).isEqualTo(
      "Can't share a slug between a feature and a module, slug \"duplicated-slug\" is duplicated"
    );
    assertThat(exception.key()).isEqualTo(ModulesGraphErrorKey.DUPLICATED_SLUG);
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.TECHNICAL);
    assertThat(exception.parameters()).containsOnly(entry("slug", "duplicated-slug"));
  }

  @Test
  void shouldGetUnknownDependencyExceptionInformation() {
    InvalidModulesGraphException exception = InvalidModulesGraphException.unknownDependency(
      Set.of(new Seed4JModuleSlug("known")),
      List.of(new Seed4JModuleSlug("remaining"))
    );

    assertThat(exception.getMessage()).isEqualTo(
      "Can't build landscape this happens if you have an unknown dependency or circular dependencies. Known elements: known and trying to find element with all known dependencies in: remaining"
    );
    assertThat(exception.key()).isEqualTo(ModulesGraphErrorKey.UNKNOWN_DEPENDENCY);
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.TECHNICAL);
  }

  @Test
  void shouldGetMissingRootElementExceptionInformation() {
    InvalidModulesGraphException exception = InvalidModulesGraphException.missingRootElement();

    assertThat(exception.getMessage()).isEqualTo("Can't build landscape, can't find any root element");
    assertThat(exception.key()).isEqualTo(ModulesGraphErrorKey.MISSING_ROOT_ELEMENT);
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.TECHNICAL);
  }
}
