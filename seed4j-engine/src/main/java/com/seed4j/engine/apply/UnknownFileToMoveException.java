package com.seed4j.engine.apply;

import com.seed4j.api.error.GeneratorException;

class UnknownFileToMoveException extends GeneratorException {

  public UnknownFileToMoveException(String filename) {
    super(userInput(ApplyErrorKey.UNKNOWN_FILE_TO_MOVE).message(buildMessage(filename)).addParameter("file", filename));
  }

  private static String buildMessage(String filename) {
    return "Can't move %s, can't find it in project".formatted(filename);
  }
}
