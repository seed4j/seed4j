package com.seed4j.module.domain;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.Assert;
import com.seed4j.api.properties.Seed4JModuleProperties;
import java.util.Collection;

public record Seed4JModulesToApply(Collection<Seed4JModuleSlug> slugs, Seed4JModuleProperties properties) {
  public Seed4JModulesToApply {
    Assert.notEmpty("slugs", slugs);
    Assert.notNull("properties", properties);
  }
}
