package com.seed4j.api.moduledependency;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.Seed4JSlug;
import com.seed4j.api.error.Assert;

public record Seed4JModuleDependency(Seed4JModuleSlug module) implements Seed4JLandscapeDependency {
  public Seed4JModuleDependency {
    Assert.notNull("module", module);
  }

  @Override
  public Seed4JSlug slug() {
    return module();
  }

  @Override
  public Seed4JLandscapeElementType type() {
    return Seed4JLandscapeElementType.MODULE;
  }
}
