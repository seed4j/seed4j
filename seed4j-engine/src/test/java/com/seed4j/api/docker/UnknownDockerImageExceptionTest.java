package com.seed4j.api.docker;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.api.error.ErrorCause;
import org.junit.jupiter.api.Test;

@UnitTest
class UnknownDockerImageExceptionTest {

  @Test
  void shouldGetExceptionInformation() {
    UnknownDockerImageException exception = new UnknownDockerImageException(new DockerImageName("image name"));

    assertThat(exception.getMessage()).isEqualTo(
      "Can't find image image name, declare it in your dependencies versions files (Dockerfile)"
    );
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.TECHNICAL);
    assertThat(exception.key()).isEqualTo(DockerErrorKey.UNKNOWN_DOCKER_IMAGE);
    assertThat(exception.parameters()).containsOnly(entry("imageName", "image name"));
  }
}
