package com.seed4j.project.domain;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.api.error.ErrorCause;
import org.junit.jupiter.api.Test;

@UnitTest
class UnknownProjectExceptionTest {

  @Test
  void shouldGetExceptionInformation() {
    UnknownProjectException exception = new UnknownProjectException();

    assertThat(exception.getMessage()).isEqualTo("A user tried to download an unknown project");
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.USER_INPUT);
    assertThat(exception.key()).isEqualTo(ProjectErrorKey.UNKNOWN_PROJECT);
  }
}
