package com.seed4j.server.module.infrastructure.primary;

import com.seed4j.api.error.Seed4JException;

class InvalidSourcePropertiesException extends Seed4JException {

  public InvalidSourcePropertiesException(int index) {
    super(
      technical(SourcesPropertiesErrorKey.INVALID_SOURCE_PROPERTIES)
        .message("seed4j.sources[%d] must declare either a coordinate or a path".formatted(index))
        .addParameter("index", String.valueOf(index))
    );
  }
}
