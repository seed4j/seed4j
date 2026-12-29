package com.seed4j.api.javaproperties;

import com.seed4j.api.error.Assert;

public record Comment(String value) {
  public Comment {
    Assert.notBlank("value", value);
  }

  public String get() {
    return value();
  }
}
