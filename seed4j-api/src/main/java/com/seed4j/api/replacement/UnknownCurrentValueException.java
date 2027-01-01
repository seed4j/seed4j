package com.seed4j.api.replacement;

import com.seed4j.api.error.Seed4JException;

class UnknownCurrentValueException extends Seed4JException {

  public UnknownCurrentValueException(String currentValue, String content) {
    super(userInput(ReplacementErrorKey.UNKNOWN_CURRENT_VALUE).message(buildMessage(currentValue, content)));
  }

  private static String buildMessage(String currentValue, String content) {
    return "Can't find \"%s\" in %s".formatted(currentValue, content);
  }
}
