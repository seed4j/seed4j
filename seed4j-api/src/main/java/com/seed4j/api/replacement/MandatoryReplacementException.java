package com.seed4j.api.replacement;

import com.seed4j.api.error.Seed4JException;

public class MandatoryReplacementException extends Seed4JException {

  public MandatoryReplacementException(Throwable cause) {
    super(technical(ReplacementErrorKey.MANDATORY_REPLACEMENT_ERROR).message("Error applying mandatory replacement").cause(cause));
  }
}
