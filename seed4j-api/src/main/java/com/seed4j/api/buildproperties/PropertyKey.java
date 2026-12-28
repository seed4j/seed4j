package com.seed4j.api.buildproperties;

import com.seed4j.api.error.Assert;

public record PropertyKey(String key) {
  public PropertyKey {
    Assert.notBlank("key", key);
  }

  public String get() {
    return key();
  }
}
