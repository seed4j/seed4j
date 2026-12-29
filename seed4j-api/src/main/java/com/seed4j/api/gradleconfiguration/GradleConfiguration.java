package com.seed4j.api.gradleconfiguration;

import com.seed4j.api.error.Assert;

public record GradleConfiguration(String configuration) {
  public GradleConfiguration {
    Assert.notBlank("configuration", configuration);
  }

  public String get() {
    return configuration();
  }
}
