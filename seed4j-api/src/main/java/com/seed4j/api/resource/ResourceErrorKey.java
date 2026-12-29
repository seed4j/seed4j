package com.seed4j.api.resource;

import com.seed4j.api.error.ErrorKey;

enum ResourceErrorKey implements ErrorKey {
  INVALID_TAG("invalid-tag");

  private final String key;

  ResourceErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
