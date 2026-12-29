package com.seed4j.modules;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.engine.Seed4JEngine;
import com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

@UnitTest
class CoreModulesDiscoveryTest {

  @Test
  void shouldProvideEveryCoreModule() {
    assertThat(
      Seed4JEngine.create()
        .modules()
        .stream()
        .map(Seed4JModuleResource::slug)
        .map(slug -> slug.get())
    ).containsAll(Arrays.stream(Seed4JCoreModuleSlug.values()).map(Seed4JCoreModuleSlug::get).toList());
  }
}
