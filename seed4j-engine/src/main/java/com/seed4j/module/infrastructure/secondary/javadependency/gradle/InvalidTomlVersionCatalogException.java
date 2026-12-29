package com.seed4j.module.infrastructure.secondary.javadependency.gradle;

import com.seed4j.api.error.GeneratorException;

class InvalidTomlVersionCatalogException extends GeneratorException {

  public InvalidTomlVersionCatalogException(Throwable cause) {
    super(
      userInput(GradleDependencyErrorKey.INVALID_TOML_VERSION_CATALOG)
        .message("Your gradle/libs.versions.toml file is invalid")
        .cause(cause)
    );
  }
}
