package com.seed4j.api.resource;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.api.error.ErrorCause;
import org.junit.jupiter.api.Test;

@UnitTest
class InvalidSeed4JModuleTagExceptionTest {

  @Test
  void shouldGetExceptionInformation() {
    InvalidSeed4JModuleTagException exception = new InvalidSeed4JModuleTagException("invalidTag");

    assertThat(exception.getMessage()).isEqualTo(
      "The module tag \"invalidTag\" is invalid (blank, bad format, whitespace...). Tag should be only lower case letters, numbers and hyphens (-)"
    );
    assertThat(exception.key()).isEqualTo(ResourceErrorKey.INVALID_TAG);
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.TECHNICAL);
    assertThat(exception.parameters()).containsOnly(entry("tag", "invalidTag"));
  }
}
