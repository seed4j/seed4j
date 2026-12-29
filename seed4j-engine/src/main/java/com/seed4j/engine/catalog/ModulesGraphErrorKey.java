package com.seed4j.engine.catalog;

import com.seed4j.api.error.ErrorKey;

enum ModulesGraphErrorKey implements ErrorKey {
  DUPLICATED_SLUG("duplicated-landscape-slug"),
  UNKNOWN_DEPENDENCY("unknown-landscape-dependency"),
  MISSING_ROOT_ELEMENT("missing-landscape-root"),
  NO_MODULES("no-modules");

  private final String key;

  ModulesGraphErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
