package com.seed4j.engine.catalog;

import static com.seed4j.engine.catalog.Seed4JModulesResourceFixture.*;
import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.resource.Seed4JModuleRank;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.engine.source.Seed4JModuleSourceId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JModulesResourcesTest {

  @Test
  void shouldNotGetModuleForUnknownSlug() {
    Seed4JModulesResources seed4JModulesResources = new Seed4JModulesResources(
      List.of(defaultModuleResourceBuilder().slug("dummy").build()),
      emptyHiddenModules()
    );

    assertThatThrownBy(() -> seed4JModulesResources.get(new Seed4JModuleSlug("dummy-2")))
      .isExactlyInstanceOf(UnknownSlugException.class)
      .hasMessageContaining("Module dummy-2 does not exist");
  }

  @Test
  void shouldBuildWithoutResources() {
    assertThat(new Seed4JModulesResources(List.of(), emptyHiddenModules()).stream()).isEmpty();
  }

  @Test
  void shouldNotBuildWithDuplicatedSlug() {
    Seed4JModuleResource resource = defaultModuleResourceBuilder().slug("dummy").build();

    assertThatThrownBy(() -> new Seed4JModulesResources(List.of(resource, resource), emptyHiddenModules())).isExactlyInstanceOf(
      DuplicatedSlugException.class
    );
  }

  @Test
  void shouldKnowModuleSource() {
    Seed4JModuleSourceId core = new Seed4JModuleSourceId("core");
    Seed4JModuleSourceId extension = new Seed4JModuleSourceId("extension");
    Map<Seed4JModuleSourceId, List<Seed4JModuleResource>> resourcesBySource = new LinkedHashMap<>();
    resourcesBySource.put(core, List.of(defaultModuleResourceBuilder().slug("init").build()));
    resourcesBySource.put(extension, List.of(defaultModuleResourceBuilder().slug("my-module").build()));

    Seed4JModulesResources resources = new Seed4JModulesResources(resourcesBySource, emptyHiddenModules());

    assertThat(resources.source(new Seed4JModuleSlug("init"))).isEqualTo(core);
    assertThat(resources.source(new Seed4JModuleSlug("my-module"))).isEqualTo(extension);
  }

  @Test
  void shouldNotKnowSourceOfResourcesWithoutSource() {
    Seed4JModulesResources resources = new Seed4JModulesResources(
      List.of(defaultModuleResourceBuilder().slug("dummy").build()),
      emptyHiddenModules()
    );

    assertThat(resources.source(new Seed4JModuleSlug("dummy"))).isEqualTo(Seed4JModuleSourceId.UNKNOWN);
  }

  @Test
  void shouldNameSourcesOfDuplicatedSlug() {
    Map<Seed4JModuleSourceId, List<Seed4JModuleResource>> resourcesBySource = new LinkedHashMap<>();
    resourcesBySource.put(new Seed4JModuleSourceId("core"), List.of(defaultModuleResourceBuilder().slug("dummy").build()));
    resourcesBySource.put(new Seed4JModuleSourceId("extension"), List.of(defaultModuleResourceBuilder().slug("dummy").build()));

    assertThatThrownBy(() -> new Seed4JModulesResources(resourcesBySource, emptyHiddenModules()))
      .isExactlyInstanceOf(DuplicatedSlugException.class)
      .hasMessageContaining("dummy")
      .hasMessageContaining("core")
      .hasMessageContaining("extension");
  }

  @Test
  void shouldNotBuildWithDependencyOnUnknownModule() {
    Map<Seed4JModuleSourceId, List<Seed4JModuleResource>> resourcesBySource = Map.of(
      new Seed4JModuleSourceId("source-a"),
      List.of(defaultModuleResourceBuilder().slug("a").moduleDependency("missing").build())
    );

    assertThatThrownBy(() -> new Seed4JModulesResources(resourcesBySource, emptyHiddenModules()))
      .isExactlyInstanceOf(UnknownDependencyException.class)
      .hasMessage("Module a of source source-a depends on missing, which no source provides");
  }

  @Test
  void shouldNotBuildWithDependencyOnUnknownFeature() {
    Map<Seed4JModuleSourceId, List<Seed4JModuleResource>> resourcesBySource = Map.of(
      new Seed4JModuleSourceId("source-a"),
      List.of(defaultModuleResourceBuilder().slug("a").featureDependency("missing-feature").build())
    );

    assertThatThrownBy(() -> new Seed4JModulesResources(resourcesBySource, emptyHiddenModules()))
      .isExactlyInstanceOf(UnknownDependencyException.class)
      .hasMessage("Module a of source source-a depends on missing-feature, which no source provides");
  }

  @Test
  void shouldNotTakeModuleSlugForFeatureDependency() {
    Seed4JModuleResource module = defaultModuleResourceBuilder().slug("shared-name").build();
    Seed4JModuleResource dependent = defaultModuleResourceBuilder().slug("a").featureDependency("shared-name").build();

    assertThatThrownBy(() -> new Seed4JModulesResources(List.of(module, dependent), emptyHiddenModules())).isExactlyInstanceOf(
      UnknownDependencyException.class
    );
  }

  @Test
  void shouldBuildWithDependenciesOnOtherSource() {
    Map<Seed4JModuleSourceId, List<Seed4JModuleResource>> resourcesBySource = new LinkedHashMap<>();
    resourcesBySource.put(
      new Seed4JModuleSourceId("source-a"),
      List.of(
        defaultModuleResourceBuilder().slug("init").build(),
        defaultModuleResourceBuilder().slug("other").feature("my-feature").build()
      )
    );
    resourcesBySource.put(
      new Seed4JModuleSourceId("source-b"),
      List.of(defaultModuleResourceBuilder().slug("b").moduleDependency("init").featureDependency("my-feature").build())
    );

    Seed4JModulesResources resources = new Seed4JModulesResources(resourcesBySource, emptyHiddenModules());

    assertThat(resources.source(new Seed4JModuleSlug("b"))).isEqualTo(new Seed4JModuleSourceId("source-b"));
  }

  @Test
  void shouldHaveMeaningfulToString() {
    var resource = defaultModuleResourceBuilder().slug("dummy").build();

    assertThat(resource.toString()).contains("Seed4JModuleResource[", "slug=dummy");
  }

  @Test
  void shouldBuildWithRankedResources() {
    var resource = defaultModuleResourceBuilder().slug("init").rank(Seed4JModuleRank.RANK_S).build();

    assertThat(resource.rank()).isEqualTo(Seed4JModuleRank.RANK_S);
  }

  @Test
  void shouldBuildWithDefaultRankedResources() {
    var resource = defaultModuleResourceBuilder().build();

    assertThat(resource.rank()).isEqualTo(Seed4JModuleRank.RANK_D);
  }
}
