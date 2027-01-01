package com.seed4j.server.project.domain.download;

import com.seed4j.api.error.Seed4JException;

class InvalidDownloadException extends Seed4JException {

  public InvalidDownloadException() {
    super(userInput(DownloadErrorKey.INVALID_DOWNLOAD).message("A user tried to download a project from a protected folder"));
  }
}
