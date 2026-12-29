package com.seed4j.engine.apply;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.api.error.ErrorCause;
import org.junit.jupiter.api.Test;

@UnitTest
class UnknownFileToMoveExceptionTest {

  @Test
  void shouldGetExceptionInformation() {
    UnknownFileToMoveException exception = new UnknownFileToMoveException("path");

    assertThat(exception.getMessage()).isEqualTo("Can't move path, can't find it in project");
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.USER_INPUT);
    assertThat(exception.key()).isEqualTo(ApplyErrorKey.UNKNOWN_FILE_TO_MOVE);
    assertThat(exception.parameters()).containsOnly(entry("file", "path"));
  }
}
