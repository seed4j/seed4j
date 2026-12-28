package com.seed4j.api.gradleplugin;

import com.seed4j.api.error.Assert;

public record GradlePluginConfiguration(String configuration) {
  public GradlePluginConfiguration {
    Assert.notBlank("configuration", configuration);
  }

  public String get() {
    return configuration();
  }
}
