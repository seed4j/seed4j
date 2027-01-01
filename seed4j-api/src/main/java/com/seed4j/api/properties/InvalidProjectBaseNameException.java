package com.seed4j.api.properties;

import com.seed4j.api.error.Seed4JException;

class InvalidProjectBaseNameException extends Seed4JException {

  public InvalidProjectBaseNameException() {
    super(
      userInput(PropertiesErrorKey.INVALID_BASE_NAME).message(
        "Project names can't have special characters, only letters (no accents) and numbers allowed"
      )
    );
  }
}
