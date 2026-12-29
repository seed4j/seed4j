package com.seed4j.module.infrastructure.secondary.git;

import com.seed4j.api.error.GeneratorException;

class GitCommitException extends GeneratorException {

  public GitCommitException(String message, Throwable cause) {
    super(technical(GitErrorKey.COMMIT_ERROR).message(message).cause(cause));
  }

  public GitCommitException(String message) {
    super(technical(GitErrorKey.COMMIT_ERROR).message(message));
  }
}
