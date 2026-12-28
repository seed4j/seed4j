package com.seed4j.api.mavenplugin;

import com.seed4j.api.error.Assert;

public record MavenPluginExecutionGoal(String goal) {
  public MavenPluginExecutionGoal {
    Assert.notBlank("goal", goal);
  }

  public String get() {
    return goal();
  }

  @Override
  public String toString() {
    return get();
  }
}
