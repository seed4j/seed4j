package com.seed4j.engine;

import static com.seed4j.module.domain.resource.Seed4JModulesResourceFixture.defaultModuleResource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.engine.Seed4JEngine.Seed4JEngineBuilder;
import com.seed4j.module.domain.Seed4JModuleApplied;
import com.seed4j.module.domain.Seed4JModuleSlug;
import com.seed4j.module.domain.Seed4JModuleToApply;
import com.seed4j.module.domain.Seed4JModulesToApply;
import com.seed4j.module.domain.properties.Seed4JModuleProperties;
import com.seed4j.module.domain.resource.Seed4JHiddenModules;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class Seed4JEngineTest {

  private static final Seed4JModuleSlug SLUG = defaultModuleResource().slug();

  @Test
  void shouldCreateEngineWithClasspathSources() {
    Seed4JEngine engine = Seed4JEngine.create();

    assertThat(engine.modules().get(SLUG)).isNotNull();
    assertThat(engine.landscape()).isNotNull();
  }

  @Test
  void shouldHideModules() {
    Seed4JEngineBuilder engine = Seed4JEngine.builder().hiddenModules(new Seed4JHiddenModules(List.of(SLUG.get()), List.of()));

    // the test classpath provides only this module: hidden, there is no module left to build the landscape from
    assertThatThrownBy(engine::build).hasMessageContaining("can't find any root element");
  }

  @Test
  void shouldDispatchAppliedModules(@TempDir Path project) {
    List<Seed4JModuleApplied> applied = new ArrayList<>();
    Seed4JEngine engine = Seed4JEngine.builder().eventsListener(applied::add).build();

    engine.apply(new Seed4JModuleToApply(SLUG, properties(project)));

    assertThat(applied).singleElement().extracting(Seed4JModuleApplied::slug).isEqualTo(SLUG);
  }

  @Test
  void shouldGetHistoryOfAppliedModules(@TempDir Path project) {
    Seed4JEngine engine = Seed4JEngine.create();

    engine.apply(new Seed4JModulesToApply(List.of(SLUG), properties(project)));

    assertThat(engine.history(project.toString()).modules()).containsExactly(SLUG.get());
  }

  @Test
  void shouldReadPresetsFromPresetFolder() {
    Seed4JEngine engine = Seed4JEngine.builder().presetFolder("engine-presets").build();

    assertThat(engine.presets().presets())
      .extracting(preset -> preset.name().name())
      .containsExactly("Test preset");
  }

  private static Seed4JModuleProperties properties(Path project) {
    return new Seed4JModuleProperties(project.toString(), false, Map.of());
  }
}
