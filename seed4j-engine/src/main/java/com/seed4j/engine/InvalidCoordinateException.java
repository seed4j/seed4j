package com.seed4j.engine;

class InvalidCoordinateException extends Seed4JSourceException {

  public InvalidCoordinateException(String coordinate) {
    super(
      technical(EngineErrorKey.INVALID_COORDINATE)
        .message("Invalid module source coordinate \"%s\", expected groupId:artifactId:version".formatted(coordinate))
        .addParameter("coordinate", coordinate)
    );
  }
}
