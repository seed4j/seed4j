package com.seed4j.api.javadependency;

import com.seed4j.api.error.Assert;

public record Version(String version) {
  public Version {
    Assert.notBlank("version", version);
  }

  public String get() {
    return version();
  }

  @Override
  public String toString() {
    return get();
  }
}
