package com.seed4j.engine.git;

import com.seed4j.api.error.Seed4JException;

class GitCommitException extends Seed4JException {

  public GitCommitException(String message, Throwable cause) {
    super(technical(GitErrorKey.COMMIT_ERROR).message(message).cause(cause));
  }

  public GitCommitException(String message) {
    super(technical(GitErrorKey.COMMIT_ERROR).message(message));
  }
}
