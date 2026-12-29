package com.seed4j.engine.history;

import com.seed4j.api.error.Assert;
import com.seed4j.engine.shared.Seed4JCollections;
import java.util.HashMap;
import java.util.Map;

public record ModuleParameters(Map<String, Object> parameters) {
  public static final ModuleParameters EMPTY = new ModuleParameters(Map.of());

  public ModuleParameters(Map<String, Object> parameters) {
    this.parameters = Seed4JCollections.immutable(parameters);
  }

  public Map<String, Object> get() {
    return parameters();
  }

  public ModuleParameters merge(ModuleParameters other) {
    Assert.notNull("other", other);

    Map<String, Object> mergedParameters = new HashMap<>();
    mergedParameters.putAll(parameters);
    mergedParameters.putAll(other.parameters);

    return new ModuleParameters(mergedParameters);
  }
}
