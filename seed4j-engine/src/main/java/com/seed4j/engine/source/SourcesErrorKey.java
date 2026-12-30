package com.seed4j.engine.source;

import com.seed4j.api.error.ErrorKey;

enum SourcesErrorKey implements ErrorKey {
  DUPLICATED_SOURCE("duplicated-source"),
  EMPTY_SOURCE("empty-source"),
  UNKNOWN_SOURCE_PATH("unknown-source-path"),
  UNREADABLE_SOURCE("unreadable-source");

  private final String key;

  SourcesErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
