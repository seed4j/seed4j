package com.seed4j.server.module.infrastructure.primary;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.engine.Seed4JEngine;
import com.seed4j.server.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class ClasspathSourcesIT {

  @Autowired
  private Seed4JEngine engine;

  @Test
  void shouldUseModulesOfTestClasspath() {
    assertThat(engine.modules().get(new Seed4JModuleSlug("init")).factory().getClass().getClassLoader()).isSameAs(
      ClasspathSourcesIT.class.getClassLoader()
    );
  }
}
