package com.seed4j.api.mavenplugin;

import com.seed4j.api.error.Assert;

public record MavenPluginExecutionId(String executionId) {
  public MavenPluginExecutionId {
    Assert.notBlank("executionId", executionId);
  }

  public String get() {
    return executionId();
  }

  @Override
  public String toString() {
    return get();
  }
}
