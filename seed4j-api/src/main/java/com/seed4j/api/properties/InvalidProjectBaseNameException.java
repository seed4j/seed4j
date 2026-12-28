package com.seed4j.api.properties;

import com.seed4j.api.error.GeneratorException;

class InvalidProjectBaseNameException extends GeneratorException {

  public InvalidProjectBaseNameException() {
    super(
      badRequest(PropertiesErrorKey.INVALID_BASE_NAME).message(
        "Project names can't have special characters, only letters (no accents) and numbers allowed"
      )
    );
  }
}
