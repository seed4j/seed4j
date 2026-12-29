package com.seed4j.server.project.domain.history;

import com.seed4j.engine.shared.Seed4JCollections;
import java.util.Map;

public record ModuleParameters(Map<String, Object> parameters) {
  public ModuleParameters {
    parameters = Seed4JCollections.immutable(parameters);
  }

  public Map<String, Object> get() {
    return parameters();
  }
}
