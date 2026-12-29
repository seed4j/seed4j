package com.seed4j.server.project.domain.download;

import com.seed4j.api.error.GeneratorException;

class InvalidDownloadException extends GeneratorException {

  public InvalidDownloadException() {
    super(userInput(DownloadErrorKey.INVALID_DOWNLOAD).message("A user tried to download a project from a protected folder"));
  }
}
