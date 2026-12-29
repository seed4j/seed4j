package com.seed4j.engine.catalog;

import com.seed4j.api.error.ErrorKey;

enum ModulesResourcesErrorKey implements ErrorKey {
  DUPLICATED_SLUG("duplicated-slug"),
  UNKNOWN_SLUG("unknown-slug");

  private final String key;

  ModulesResourcesErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
