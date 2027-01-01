package com.seed4j.engine.javabuild.gradle;

import com.seed4j.api.error.Seed4JException;

class InvalidTomlVersionCatalogException extends Seed4JException {

  public InvalidTomlVersionCatalogException(Throwable cause) {
    super(
      userInput(GradleDependencyErrorKey.INVALID_TOML_VERSION_CATALOG)
        .message("Your gradle/libs.versions.toml file is invalid")
        .cause(cause)
    );
  }
}
