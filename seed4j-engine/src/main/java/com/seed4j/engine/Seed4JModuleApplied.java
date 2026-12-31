package com.seed4j.engine;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.Assert;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.engine.source.Seed4JModuleSourceId;
import java.time.Instant;

public record Seed4JModuleApplied(Seed4JModuleSlug slug, Seed4JModuleSourceId source, Seed4JModuleProperties properties, Instant time) {
  public Seed4JModuleApplied {
    Assert.notNull("slug", slug);
    Assert.notNull("source", source);
    Assert.notNull("properties", properties);
    Assert.notNull("time", time);
  }
}
