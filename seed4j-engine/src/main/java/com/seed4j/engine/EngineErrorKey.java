package com.seed4j.engine;

import com.seed4j.api.error.ErrorKey;

enum EngineErrorKey implements ErrorKey {
  INVALID_COORDINATE("invalid-coordinate");

  private final String key;

  EngineErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
