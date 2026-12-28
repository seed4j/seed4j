package com.seed4j.api.properties;

import com.seed4j.api.error.Assert;

public record Seed4JPropertyKey(String key) {
  public Seed4JPropertyKey {
    Assert.notBlank("key", key);
  }

  public String get() {
    return key();
  }

  @Override
  public String toString() {
    return key();
  }
}
