package com.seed4j.api.gradleplugin;

import com.seed4j.api.error.Assert;

public record GradlePluginSlug(String slug) {
  public GradlePluginSlug {
    Assert.notBlank("slug", slug);
  }

  public String get() {
    return slug();
  }
}
