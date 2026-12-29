package com.seed4j.module.infrastructure.secondary.javadependency.maven;

import com.seed4j.api.error.GeneratorException;

class MalformedAdditionalInformationException extends GeneratorException {

  public MalformedAdditionalInformationException(Throwable cause) {
    super(
      technical(MavenDependencyErrorKey.MALFORMED_ADDITIONAL_INFORMATION)
        .message("Malformed XML additional elements for plugin")
        .cause(cause)
    );
  }
}
