package com.seed4j.engine;

import com.seed4j.api.error.GeneratorException;

class InvalidCoordinateException extends GeneratorException {

  public InvalidCoordinateException(String coordinate) {
    super(
      technical(EngineErrorKey.INVALID_COORDINATE)
        .message("Invalid module source coordinate \"%s\", expected groupId:artifactId:version".formatted(coordinate))
        .addParameter("coordinate", coordinate)
    );
  }
}
