package com.seed4j.server.project.domain.download;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.api.error.ErrorCause;
import com.seed4j.server.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class InvalidDownloadExceptionTest {

  @Test
  void shouldGetExceptionInformation() {
    InvalidDownloadException exception = new InvalidDownloadException();

    assertThat(exception.getMessage()).isEqualTo("A user tried to download a project from a protected folder");
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.USER_INPUT);
    assertThat(exception.key()).isEqualTo(DownloadErrorKey.INVALID_DOWNLOAD);
  }
}
