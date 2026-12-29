package com.seed4j.module.domain.resource;

import com.seed4j.api.resource.Seed4JModuleRank;
import com.seed4j.api.resource.Seed4JModuleSlugFactory;

record FakeSeed4JModuleSlugFactory(String slug, Seed4JModuleRank rank) implements Seed4JModuleSlugFactory {
  @Override
  public String get() {
    return slug;
  }

  @Override
  public Seed4JModuleRank rank() {
    return rank;
  }
}
