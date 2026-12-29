package com.seed4j.server.module.infrastructure.primary;

import com.seed4j.api.error.ErrorKey;

enum ProjectFolderErrorKey implements ErrorKey {
  INVALID_FOLDER("invalid-project-folder");

  private final String key;

  ProjectFolderErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
