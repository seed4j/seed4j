package com.seed4j.server.project.infrastructure.secondary;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.api.error.ErrorCause;
import com.seed4j.server.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class ProjectZippingExceptionTest {

  @Test
  void shouldGetExceptionWithMessageInformation() {
    ProjectZippingException exception = new ProjectZippingException("This is an error");

    assertThat(exception.getMessage()).isEqualTo("This is an error");
    assertThat(exception.key()).isEqualTo(ProjectErrorKey.ZIPPING_ERROR);
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.TECHNICAL);
  }

  @Test
  void shouldGetExceptionWithCauseInformation() {
    var cause = new RuntimeException();
    ProjectZippingException exception = new ProjectZippingException(cause);

    assertThat(exception.getMessage()).isEqualTo("Error creating zip file");
    assertThat(exception.getCause()).isEqualTo(cause);
    assertThat(exception.key()).isEqualTo(ProjectErrorKey.ZIPPING_ERROR);
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.TECHNICAL);
  }
}
