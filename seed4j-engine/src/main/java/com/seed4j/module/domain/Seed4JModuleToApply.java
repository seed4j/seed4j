package com.seed4j.module.domain;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.Assert;
import com.seed4j.api.properties.Seed4JModuleProperties;

public record Seed4JModuleToApply(Seed4JModuleSlug slug, Seed4JModuleProperties properties) {
  public Seed4JModuleToApply {
    Assert.notNull("slug", slug);
    Assert.notNull("properties", properties);
  }

  public boolean commitNeeded() {
    return properties().commitNeeded();
  }
}
