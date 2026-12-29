package com.seed4j.api.nodejs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import com.seed4j.UnitTest;
import com.seed4j.api.error.ErrorCause;
import com.seed4j.module.domain.nodejs.TestNodePackagesVersionSource;
import org.junit.jupiter.api.Test;

@UnitTest
class UnknownNodePackageExceptionTest {

  @Test
  void shouldGetExceptionInformation() {
    UnknownNodePackageException exception = new UnknownNodePackageException(
      new NodePackageName("package-name"),
      TestNodePackagesVersionSource.ANGULAR.build()
    );

    assertThat(exception.getMessage()).isEqualTo("Can't find package-name version in angular package.json, forgot to add it?");
    assertThat(exception.key()).isEqualTo(NodeErrorKey.UNKNOWN_PACKAGE);
    assertThat(exception.errorCause()).isEqualTo(ErrorCause.TECHNICAL);
    assertThat(exception.parameters()).containsOnly(entry("packageName", "package-name"), entry("packageSource", "angular"));
  }
}
