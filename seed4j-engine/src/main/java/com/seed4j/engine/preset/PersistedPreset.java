package com.seed4j.engine.preset;

import com.seed4j.engine.catalog.Seed4JModuleSlugs;
import java.util.Collection;

record PersistedPreset(String name, Collection<String> modules) {
  public Preset toDomain() {
    return new Preset(PresetName.from(name), Seed4JModuleSlugs.from(modules));
  }
}
