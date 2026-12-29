package com.seed4j.module.domain.resource;

import static com.seed4j.module.domain.resource.Seed4JModulesResourceFixture.*;
import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.MissingMandatoryValueException;
import com.seed4j.api.resource.Seed4JModuleRank;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.module.domain.source.Seed4JModuleSourceId;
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
  void shouldNotBuildWithoutResources() {
    assertThatThrownBy(() -> new Seed4JModulesResources(List.of(), emptyHiddenModules()))
      .isExactlyInstanceOf(MissingMandatoryValueException.class)
      .hasMessageContaining("modulesResources");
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
