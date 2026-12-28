package com.seed4j.api.mavenplugin;

import com.seed4j.api.error.Assert;

public record MavenPluginConfiguration(String configuration) {
  public MavenPluginConfiguration {
    Assert.notBlank("configuration", configuration);
  }

  public String get() {
    return configuration();
  }

  @Override
  public String toString() {
    return get();
  }
}
