package com.seed4j.api.packagejson;

import com.seed4j.api.error.Assert;

public record ScriptKey(String key) {
  public ScriptKey {
    Assert.notBlank("key", key);
  }

  public String get() {
    return key();
  }
}
