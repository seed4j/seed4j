package com.seed4j.engine.catalog;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.Assert;
import java.util.Collection;

public record Seed4JModuleSlugs(Collection<Seed4JModuleSlug> modules) {
  public Seed4JModuleSlugs {
    Assert.notEmpty("modules", modules);
  }

  public static Seed4JModuleSlugs from(Collection<String> modules) {
    return new Seed4JModuleSlugs(modules.stream().map(Seed4JModuleSlug::new).toList());
  }
}
