package com.seed4j.api;

import com.seed4j.api.error.ErrorKey;

enum ModuleErrorKey implements ErrorKey {
  INVALID_SLUG("invalid-slug");

  private final String key;

  ModuleErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
