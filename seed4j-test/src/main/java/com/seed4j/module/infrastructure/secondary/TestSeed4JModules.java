package com.seed4j.module.infrastructure.secondary;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.resource.Seed4JModuleRank;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.api.resource.Seed4JModuleSlugFactory;
import com.seed4j.api.resource.Seed4JModuleTags;
import com.seed4j.engine.Seed4JEngine;
import com.seed4j.engine.Seed4JModuleToApply;
import java.util.List;

/**
 * Applies a module in tests with the module sources of the test classpath: the project under test (the folders of the
 * classpath, its classes come first), seed4j-core-modules and the other extensions it depends on, with their
 * dependencies versions files.
 */
public final class TestSeed4JModules {

  private static final Seed4JModuleSlug SLUG = new Seed4JModuleSlug("test-module");

  private TestSeed4JModules() {}

  static void apply(Seed4JModule module) {
    Seed4JEngine.builder()
      .modules(List.of(resource(module)))
      .build()
      .apply(new Seed4JModuleToApply(SLUG, module.properties()));
  }

  private static Seed4JModuleResource resource(Seed4JModule module) {
    return Seed4JModuleResource.builder()
      .slug(new TestModuleSlug())
      .withoutProperties()
      .apiDoc("test", "Test module")
      .standalone()
      .tags(Seed4JModuleTags.builder().build())
      .factory(properties -> module);
  }

  private static final class TestModuleSlug implements Seed4JModuleSlugFactory {

    @Override
    public String get() {
      return SLUG.get();
    }

    @Override
    public Seed4JModuleRank rank() {
      return Seed4JModuleRank.RANK_D;
    }
  }
}
