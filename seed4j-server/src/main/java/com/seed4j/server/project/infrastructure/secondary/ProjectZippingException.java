package com.seed4j.server.project.infrastructure.secondary;

import com.seed4j.api.error.GeneratorException;

class ProjectZippingException extends GeneratorException {

  public ProjectZippingException(String message) {
    super(technical(ProjectErrorKey.ZIPPING_ERROR).message(message));
  }

  public ProjectZippingException(Throwable cause) {
    super(technical(ProjectErrorKey.ZIPPING_ERROR).message("Error creating zip file").cause(cause));
  }
}
