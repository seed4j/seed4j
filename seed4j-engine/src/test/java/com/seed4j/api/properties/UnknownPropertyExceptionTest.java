package com.seed4j.api.properties;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.api.error.ErrorCause;
import org.junit.jupiter.api.Test;

@UnitTest
class UnknownPropertyExceptionTest {

  @Test
  void shouldGetExceptionInformation() {
    UnknownPropertyException exception = new UnknownPropertyException("unknown");

    assertThat(exception.getMessage()).isEqualTo("Unknown property unknown");
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.USER_INPUT);
    assertThat(exception.key()).isEqualTo(PropertiesErrorKey.UNKNOWN_PROPERTY);
    assertThat(exception.parameters()).containsOnly(entry("key", "unknown"));
  }
}
