package com.seed4j.server.project.domain;

import com.seed4j.api.error.GeneratorException;

public class UnknownProjectException extends GeneratorException {

  public UnknownProjectException() {
    super(userInput(ProjectErrorKey.UNKNOWN_PROJECT).message("A user tried to download an unknown project"));
  }
}
