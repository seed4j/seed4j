package com.seed4j.api.nodejs;

import com.seed4j.api.error.ErrorKey;

enum NodeErrorKey implements ErrorKey {
  UNKNOWN_PACKAGE("unknown-node-package");

  private final String key;

  NodeErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
