package com.seed4j.api.javadependency;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.api.error.ErrorStatus;
import com.seed4j.api.javabuild.VersionSlug;
import org.junit.jupiter.api.Test;

@UnitTest
class UnknownJavaVersionSlugExceptionTest {

  @Test
  void shouldGetExceptionInformation() {
    UnknownJavaVersionSlugException exception = new UnknownJavaVersionSlugException(new VersionSlug("version-slug"));

    assertThat(exception.getMessage()).isEqualTo(
      "Can't find property version-slug.version, declare it in your dependencies versions files (Maven pom.xml or Gradle versions catalog)"
    );
    assertThat(exception.status()).isEqualTo(ErrorStatus.INTERNAL_SERVER_ERROR);
    assertThat(exception.key()).isEqualTo(JavaDependencyErrorKey.UNKNOWN_VERSION);
    assertThat(exception.parameters()).containsOnly(entry("versionSlug", "version-slug.version"));
  }
}
