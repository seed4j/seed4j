package com.seed4j.engine.javabuild.maven;

import com.seed4j.api.error.Seed4JException;

class MalformedAdditionalInformationException extends Seed4JException {

  public MalformedAdditionalInformationException(Throwable cause) {
    super(
      technical(MavenDependencyErrorKey.MALFORMED_ADDITIONAL_INFORMATION)
        .message("Malformed XML additional elements for plugin")
        .cause(cause)
    );
  }
}
