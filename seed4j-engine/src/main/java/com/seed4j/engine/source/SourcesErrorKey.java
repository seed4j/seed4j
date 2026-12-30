package com.seed4j.engine.source;

import com.seed4j.api.error.ErrorKey;

enum SourcesErrorKey implements ErrorKey {
  EMPTY_SOURCE("empty-source"),
  UNKNOWN_SOURCE_PATH("unknown-source-path");

  private final String key;

  SourcesErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
