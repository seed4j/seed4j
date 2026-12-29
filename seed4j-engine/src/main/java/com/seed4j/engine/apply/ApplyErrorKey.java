package com.seed4j.engine.apply;

import com.seed4j.api.error.ErrorKey;

enum ApplyErrorKey implements ErrorKey {
  UNKNOWN_FILE_TO_DELETE("unknown-file-to-delete"),
  UNKNOWN_FILE_TO_MOVE("unknown-file-to-move");

  private final String key;

  ApplyErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
