package com.seed4j.server.module.infrastructure.primary;

import com.seed4j.api.error.GeneratorException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
class InvalidProjectFolderException extends GeneratorException {

  public InvalidProjectFolderException(String folder) {
    super(userInput(ProjectFolderErrorKey.INVALID_FOLDER).message("Project folder is not valid: " + folder));
  }
}
