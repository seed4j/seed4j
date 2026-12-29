package com.seed4j.api.buildproperties;

import com.seed4j.api.error.Assert;

public record PropertyValue(String value) {
  public PropertyValue {
    Assert.notNull("value", value);
  }

  public String get() {
    return value();
  }
}
