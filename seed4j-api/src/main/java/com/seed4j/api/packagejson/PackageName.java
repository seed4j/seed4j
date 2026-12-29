package com.seed4j.api.packagejson;

import com.seed4j.api.error.Assert;

public record PackageName(String packageName) {
  public PackageName {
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
