package com.seed4j.server.project.domain.download;

import com.seed4j.api.error.ErrorKey;

enum DownloadErrorKey implements ErrorKey {
  INVALID_DOWNLOAD("invalid-download-folder");

  private final String key;

  DownloadErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
