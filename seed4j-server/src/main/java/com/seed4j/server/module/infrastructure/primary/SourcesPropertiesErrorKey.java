package com.seed4j.server.module.infrastructure.primary;

import com.seed4j.api.error.ErrorKey;

enum SourcesPropertiesErrorKey implements ErrorKey {
  INVALID_SOURCE_PROPERTIES("invalid-source-properties");

  private final String key;

  SourcesPropertiesErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
