package com.seed4j.engine.git;

import com.seed4j.api.error.Seed4JException;

class GitInitException extends Seed4JException {

  public GitInitException(String message, Throwable cause) {
    super(technical(GitErrorKey.INIT_ERROR).message(message).cause(cause));
  }
}
