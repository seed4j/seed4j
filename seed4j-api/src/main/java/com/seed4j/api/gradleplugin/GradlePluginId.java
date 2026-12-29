package com.seed4j.api.gradleplugin;

import com.seed4j.api.error.Assert;

public record GradlePluginId(String id) {
  public GradlePluginId {
    Assert.notNull("id", id);
  }

  public String get() {
    return id();
  }
}
