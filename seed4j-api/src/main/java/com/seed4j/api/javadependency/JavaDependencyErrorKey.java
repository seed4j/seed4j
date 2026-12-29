package com.seed4j.api.javadependency;

import com.seed4j.api.error.ErrorKey;

enum JavaDependencyErrorKey implements ErrorKey {
  UNKNOWN_VERSION("unknown-java-version");

  private final String key;

  JavaDependencyErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
