package com.seed4j.server.project.domain.history;

import com.seed4j.api.error.Assert;
import com.seed4j.engine.shared.Seed4JCollections;
import com.seed4j.server.project.domain.ModuleSlug;
import java.util.Collection;

public record ProjectHistory(Collection<ModuleSlug> modules, ModuleParameters properties) {
  public ProjectHistory {
    Assert.notNull("properties", properties);

    modules = Seed4JCollections.immutable(modules);
  }
}
