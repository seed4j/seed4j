package com.seed4j.api.properties;

import com.seed4j.api.error.GeneratorException;

class UnknownPropertyException extends GeneratorException {

  public UnknownPropertyException(String key) {
    super(
      badRequest(PropertiesErrorKey.UNKNOWN_PROPERTY)
        .message("Unknown property " + key)
        .addParameter("key", key)
    );
  }
}
