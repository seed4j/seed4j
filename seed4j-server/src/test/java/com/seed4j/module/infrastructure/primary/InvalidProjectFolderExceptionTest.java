package com.seed4j.module.infrastructure.primary;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.api.error.ErrorCause;
import org.junit.jupiter.api.Test;

@UnitTest
class InvalidProjectFolderExceptionTest {

  @Test
  void shouldGetExceptionInformation() {
    InvalidProjectFolderException exception = new InvalidProjectFolderException("/growth");

    assertThat(exception.getMessage()).isEqualTo("Project folder is not valid: /growth");
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.USER_INPUT);
    assertThat(exception.key()).isEqualTo(ProjectFolderErrorKey.INVALID_FOLDER);
  }
}
