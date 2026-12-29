package com.seed4j.engine.preset;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Collection;

record PersistedPresets(@JsonProperty("presets") Collection<PersistedPreset> presets) {
  public Collection<Preset> toDomain() {
    return presets.stream().map(PersistedPreset::toDomain).toList();
  }
}
