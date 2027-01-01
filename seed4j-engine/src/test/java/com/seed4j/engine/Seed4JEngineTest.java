package com.seed4j.engine;

import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.to;
import static com.seed4j.engine.catalog.Seed4JModulesResourceFixture.defaultModuleResource;
import static com.seed4j.engine.catalog.Seed4JModulesResourceFixture.defaultModuleResourceBuilder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.Seed4JException;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.engine.Seed4JEngine.Seed4JEngineBuilder;
import com.seed4j.engine.catalog.Seed4JHiddenModules;
import com.seed4j.engine.preset.Presets;
import com.seed4j.engine.sourcesresolution.Seed4JApiVersion;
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
  void shouldGiveTheSeed4JApiVersionWithoutAnEngine() {
    assertThat(Seed4JEngine.apiVersion())
      .matches("\\d+\\.\\d+\\.\\d+(-[\\w.]+)?")
      .startsWith(Seed4JApiVersion.host() + ".");
  }

  @Test
  void shouldCreateEngineWithClasspathSources() {
    Seed4JEngine engine = Seed4JEngine.create();

    assertThat(engine.modules().get(SLUG)).isNotNull();
    assertThat(engine.graph()).isNotNull();
  }

  @Test
  void shouldHideModulesAndTheirDependents() {
    Seed4JEngine engine = Seed4JEngine.builder()
      .hiddenModules(new Seed4JHiddenModules(List.of("hidden-module"), List.of()))
      .build();

    assertThat(engine.modules().stream()).extracting(Seed4JModuleResource::slug).containsExactly(SLUG);
  }

  @Test
  void shouldExplainWhenNoSourceProvidesModules() {
    Seed4JEngineBuilder engine = Seed4JEngine.builder().modules(List.of());

    assertThatThrownBy(engine::build)
      .isInstanceOfSatisfying(Seed4JException.class, exception -> assertThat(exception.key().get()).isEqualTo("no-modules"))
      .hasMessageContaining("No module found");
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

  @Test
  void shouldReadPresetsFromGivenRepository() {
    Presets presets = new Presets(List.of());
    Seed4JEngine engine = Seed4JEngine.builder()
      .presets(() -> presets)
      .build();

    assertThat(engine.presets()).isSameAs(presets);
  }

  @Test
  void shouldApplyGivenModulesWithClasspathSourcesFiles(@TempDir Path project) {
    Seed4JModuleResource given = defaultModuleResourceBuilder()
      .slug("given-module")
      .factory(properties -> moduleBuilder(properties).files().add(from("init/gitignore"), to(".gitignore")).and().build())
      .build();
    Seed4JEngine engine = Seed4JEngine.builder().modules(List.of(given)).build();

    engine.apply(new Seed4JModuleToApply(given.slug(), properties(project)));

    assertThat(project.resolve(".gitignore")).exists();
    assertThat(engine.modules().stream()).containsExactly(given);
  }

  private static Seed4JModuleProperties properties(Path project) {
    return new Seed4JModuleProperties(project.toString(), false, Map.of());
  }
}
