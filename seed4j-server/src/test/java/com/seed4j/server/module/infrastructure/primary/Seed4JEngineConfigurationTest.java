package com.seed4j.server.module.infrastructure.primary;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.engine.Seed4JEngine;
import com.seed4j.server.UnitTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

@UnitTest
class Seed4JEngineConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withUserConfiguration(Seed4JEngineConfiguration.class)
    .withPropertyValues("seed4j.sources-from-classpath=true");

  @Test
  void shouldHideConfiguredModules() {
    contextRunner.withPropertyValues("seed4j.hidden-resources.slugs=seed4j-extension").run(context -> {
      Seed4JEngine engine = context.getBean(Seed4JEngine.class);

      assertThat(
        engine
          .modules()
          .stream()
          .map(module -> module.slug().get())
      )
        .contains("init")
        .doesNotContain("seed4j-extension");
    });
  }

  @Test
  void shouldReadPresetsFromConfiguredFolder() {
    contextRunner.withPropertyValues("seed4j.preset-folder=test-presets").run(context -> {
      Seed4JEngine engine = context.getBean(Seed4JEngine.class);

      assertThat(engine.presets().presets())
        .extracting(preset -> preset.name().name())
        .containsExactly("test preset one", "test preset two");
    });
  }
}
