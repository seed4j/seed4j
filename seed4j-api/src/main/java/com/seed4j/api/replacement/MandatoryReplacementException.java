package com.seed4j.api.replacement;

import com.seed4j.api.error.GeneratorException;

public class MandatoryReplacementException extends GeneratorException {

  public MandatoryReplacementException(Throwable cause) {
    super(
      internalServerError(ReplacementErrorKey.MANDATORY_REPLACEMENT_ERROR).message("Error applying mandatory replacement").cause(cause)
    );
  }
}
