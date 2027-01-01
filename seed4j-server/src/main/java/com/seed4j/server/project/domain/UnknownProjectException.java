package com.seed4j.server.project.domain;

import com.seed4j.api.error.Seed4JException;

public class UnknownProjectException extends Seed4JException {

  public UnknownProjectException() {
    super(userInput(ProjectErrorKey.UNKNOWN_PROJECT).message("A user tried to download an unknown project"));
  }
}
