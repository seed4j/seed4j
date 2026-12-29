package com.seed4j.api.nodejs;

import com.seed4j.api.error.Assert;

public record NodePackageVersion(String version) {
  public NodePackageVersion {
    Assert.notBlank("version", version);
  }

  public String get() {
    return version();
  }

  public String majorVersion() {
    return version().split("\\.", -1)[0];
  }

  @Override
  public String toString() {
    return version;
  }
}
