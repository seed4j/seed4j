package com.seed4j.module.domain.preset;

import com.seed4j.api.error.Assert;
import com.seed4j.module.domain.Seed4JModuleSlugs;

public record Preset(PresetName name, Seed4JModuleSlugs modules) {
  public Preset {
    Assert.notNull("name", name);
    Assert.notNull("modules", modules);
  }
}
