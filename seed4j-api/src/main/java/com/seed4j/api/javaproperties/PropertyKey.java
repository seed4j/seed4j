package com.seed4j.api.javaproperties;

import com.seed4j.api.error.Assert;

public record PropertyKey(String key) implements Comparable<PropertyKey> {
  public PropertyKey {
    Assert.notBlank("key", key);
  }

  public String get() {
    return key();
  }

  @Override
  public int compareTo(PropertyKey other) {
    return key.compareTo(other.key);
  }
}
