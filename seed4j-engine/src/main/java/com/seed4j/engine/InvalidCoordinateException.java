package com.seed4j.engine;

import com.seed4j.api.error.Seed4JException;

class InvalidCoordinateException extends Seed4JException {

  public InvalidCoordinateException(String coordinate) {
    super(
      technical(EngineErrorKey.INVALID_COORDINATE)
        .message("Invalid module source coordinate \"%s\", expected groupId:artifactId:version".formatted(coordinate))
        .addParameter("coordinate", coordinate)
    );
  }
}
