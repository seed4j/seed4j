package com.seed4j.module.infrastructure.secondary.javadependency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import com.seed4j.UnitTest;
import com.seed4j.api.error.ErrorCause;
import com.seed4j.api.properties.Seed4JProjectFolder;
import org.junit.jupiter.api.Test;

@UnitTest
class MissingJavaBuildConfigurationExceptionTest {

  @Test
  void shouldGetExceptionInformation() {
    MissingJavaBuildConfigurationException exception = new MissingJavaBuildConfigurationException(new Seed4JProjectFolder("folder"));

    assertThat(exception.getMessage()).isEqualTo("Can't find any java build tool configuration in folder");
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.USER_INPUT);
    assertThat(exception.key()).isEqualTo(JavaDependencyErrorKey.MISSING_BUILD_CONFIGURATION);
    assertThat(exception.parameters()).containsOnly(entry("folder", "folder"));
  }
}
