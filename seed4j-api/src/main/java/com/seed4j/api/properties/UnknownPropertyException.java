package com.seed4j.api.properties;

import com.seed4j.api.error.Seed4JException;

class UnknownPropertyException extends Seed4JException {

  public UnknownPropertyException(String key) {
    super(
      userInput(PropertiesErrorKey.UNKNOWN_PROPERTY)
        .message("Unknown property " + key)
        .addParameter("key", key)
    );
  }
}
