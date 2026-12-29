package com.seed4j.engine.preset;

import com.seed4j.api.error.Assert;
import com.seed4j.engine.catalog.Seed4JModuleSlugs;

public record Preset(PresetName name, Seed4JModuleSlugs modules) {
  public Preset {
    Assert.notNull("name", name);
    Assert.notNull("modules", modules);
  }
}
