package com.seed4j.api.error;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.shared.error.infrastructure.primary.GeneratorExceptionFactory;
import java.util.Map;
import org.junit.jupiter.api.Test;

@UnitTest
class GeneratorExceptionTest {

  @Test
  void shouldGetMinimalGeneratorExceptionFromDomain() {
    GeneratorException exception = GeneratorException.builder(null).build();

    assertThat(exception.key()).isEqualTo(StandardErrorKey.INTERNAL_SERVER_ERROR);
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.TECHNICAL);
    assertThat(exception.getMessage()).isEqualTo("An error occurred");
    assertThat(exception.getCause()).isNull();
    assertThat(exception.parameters()).isEmpty();
  }

  @Test
  void shouldBeTechnicalWithoutExplicitCauseFromPrimary() {
    GeneratorException exception = GeneratorExceptionFactory.buildEmptyException();

    assertThat(exception.key()).isEqualTo(StandardErrorKey.INTERNAL_SERVER_ERROR);
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.TECHNICAL);
    assertThat(exception.getMessage()).isEqualTo("An error occurred");
    assertThat(exception.getCause()).isNull();
    assertThat(exception.parameters()).isEmpty();
  }

  @Test
  void shouldGetFullGeneratorException() {
    var cause = new RuntimeException();
    GeneratorException exception = GeneratorException.builder(StandardErrorKey.BAD_REQUEST)
      .message("This is an error")
      .cause(cause)
      .addParameter("parameter", "value")
      .addParameters(Map.of("key", "value"))
      .errorCause(ErrorCause.USER_INPUT)
      .build();

    assertThat(exception.key()).isEqualTo(StandardErrorKey.BAD_REQUEST);
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.USER_INPUT);
    assertThat(exception.getMessage()).isEqualTo("This is an error");
    assertThat(exception.getCause()).isEqualTo(cause);
    assertThat(exception.parameters()).containsOnly(entry("parameter", "value"), entry("key", "value"));
  }

  @Test
  void shouldKeepUserInputCause() {
    GeneratorException exception = GeneratorException.userInput(StandardErrorKey.BAD_REQUEST).build();

    assertThat(exception.errorCause()).isEqualTo(ErrorCause.USER_INPUT);
  }

  @Test
  void shouldKeepTechnicalCause() {
    GeneratorException exception = GeneratorException.technical(StandardErrorKey.BAD_REQUEST).build();

    assertThat(exception.errorCause()).isEqualTo(ErrorCause.TECHNICAL);
  }

  @Test
  void shouldGetTechnicalErrorException() {
    var cause = new RuntimeException();
    GeneratorException exception = GeneratorException.technicalError("This is a problem", cause);

    assertThat(exception.getMessage()).isEqualTo("This is a problem");
    assertThat(exception.key()).isEqualTo(StandardErrorKey.INTERNAL_SERVER_ERROR);
    assertThat(exception.getCause()).isEqualTo(cause);
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.TECHNICAL);
  }
}
