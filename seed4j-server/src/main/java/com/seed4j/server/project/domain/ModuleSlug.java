package com.seed4j.server.project.domain;

import com.seed4j.api.error.Assert;

public record ModuleSlug(String slug) {
  public ModuleSlug {
    Assert.field("slug", slug).notBlank().maxLength(255);
  }

  public String get() {
    return slug();
  }
}
