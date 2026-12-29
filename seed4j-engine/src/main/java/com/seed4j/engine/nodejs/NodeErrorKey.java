package com.seed4j.engine.nodejs;

import com.seed4j.api.error.ErrorKey;

enum NodeErrorKey implements ErrorKey {
  INSTALL_ERROR("install-error"),
  MISSING_PACKAGE_JSON("missing-package-json");

  private final String key;

  NodeErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
