package com.seed4j.engine.javabuild.gradle;

import com.seed4j.api.error.ErrorKey;

enum GradleDependencyErrorKey implements ErrorKey {
  INVALID_TOML_VERSION_CATALOG("invalid-toml-version-catalog-file"),
  MISSING_PROFILE("missing-gradle-profile");

  private final String key;

  GradleDependencyErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
