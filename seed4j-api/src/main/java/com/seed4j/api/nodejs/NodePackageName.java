package com.seed4j.api.nodejs;

import com.seed4j.api.error.Assert;

public record NodePackageName(String packageName) {
  public NodePackageName {
    Assert.notBlank("packageName", packageName);
  }

  public String get() {
    return packageName();
  }

  @Override
  public String toString() {
    return packageName;
  }
}
