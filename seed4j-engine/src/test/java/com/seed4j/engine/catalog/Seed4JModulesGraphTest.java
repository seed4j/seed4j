package com.seed4j.engine.catalog;

import static com.seed4j.api.resource.Seed4JModuleRank.*;
import static com.seed4j.engine.apply.Seed4JEngineFixture.*;
import static com.seed4j.engine.catalog.Seed4JModulesGraphFixture.*;
import static com.seed4j.engine.catalog.Seed4JModulesGraphFixture.moduleResources;
import static com.seed4j.engine.catalog.Seed4JModulesResourceFixture.*;
import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JFeatureSlug;
import com.seed4j.api.moduledependency.Seed4JFeatureDependency;
import com.seed4j.api.moduledependency.Seed4JLandscapeDependency;
import com.seed4j.api.resource.Seed4JModuleResource;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JModulesGraphTest {

  @Test
  void shouldNotBuildWithFeatureNameConflictingWithModuleName() {
    assertThatThrownBy(() -> Seed4JModulesGraph.from(moduleResources(testModule(), testFeature())))
      .isExactlyInstanceOf(InvalidModulesGraphException.class)
      .hasMessageContaining("\"test\"");
  }

  private Seed4JModuleResource testFeature() {
    return defaultModuleResourceBuilder().feature("test").build();
  }

  private Seed4JModuleResource testModule() {
    return defaultModuleResourceBuilder().slug("test").build();
  }

  @Test
  void shouldNotBuildLandscapeWithoutRootElement() {
    assertThatThrownBy(() -> Seed4JModulesGraph.from(moduleResources(defaultModuleResourceBuilder().moduleDependency("unknown").build())))
      .isExactlyInstanceOf(InvalidModulesGraphException.class)
      .hasMessageContaining("root element");
  }

  @Test
  void shouldNotBuildLandscapeWithUnknownDependency() {
    assertThatThrownBy(() ->
      Seed4JModulesGraph.from(
        moduleResources(defaultModuleResource(), defaultModuleResourceBuilder().slug("dummy").moduleDependency("unknown").build())
      )
    )
      .isExactlyInstanceOf(InvalidModulesGraphException.class)
      .hasMessageContaining("unknown dependency");
  }

  @Test
  void shouldNotBuildLandscapeWithLoopingDependencies() {
    Seed4JModuleResource root = defaultModuleResource();
    Seed4JModuleResource first = defaultModuleResourceBuilder().slug("first").moduleDependency("second").build();
    Seed4JModuleResource second = defaultModuleResourceBuilder().slug("second").moduleDependency("first").build();

    assertThatThrownBy(() -> Seed4JModulesGraph.from(moduleResources(root, first, second)))
      .isExactlyInstanceOf(InvalidModulesGraphException.class)
      .hasMessageContaining("unknown dependency");
  }

  @Test
  void shouldBuildOneLevelLandscapeFromOneModule() {
    Seed4JModulesGraph landscape = Seed4JModulesGraph.from(moduleResources(defaultModuleResource()));

    assertThat(landscape.levels().get())
      .usingRecursiveFieldByFieldElementComparator()
      .containsExactly(graphLevel(noDependencyGraphModule("slug")));
  }

  @Test
  void shouldBuildOneLevelLandscapeFromOneFeatureWithOneModule() {
    Seed4JModulesGraph landscape = Seed4JModulesGraph.from(moduleResources(defaultModuleResourceBuilder().feature("my-feature").build()));

    assertThat(landscape.levels().get())
      .usingRecursiveFieldByFieldElementComparator()
      .containsExactly(graphLevel(graphFeature("my-feature", noDependencyGraphModule("slug"))));
  }

  @Test
  void shouldBuildOneLevelLandscapeFromOneFeatureWithTwoModules() {
    Seed4JModuleResource firstModule = defaultModuleResourceBuilder().slug("first").feature("my-feature").build();
    Seed4JModuleResource secondModule = defaultModuleResourceBuilder().slug("second").feature("my-feature").build();

    Seed4JModulesGraph landscape = Seed4JModulesGraph.from(moduleResources(firstModule, secondModule));

    assertThat(landscape.levels().get())
      .usingRecursiveFieldByFieldElementComparator()
      .containsExactly(graphLevel(graphFeature("my-feature", noDependencyGraphModule("first"), noDependencyGraphModule("second"))));
  }

  @Test
  void shouldBuildTwoLevelsLandscapeFromTwoModules() {
    Seed4JModuleResource firstModule = defaultModuleResourceBuilder().slug("first").build();
    Seed4JModuleResource secondModule = defaultModuleResourceBuilder().slug("second").moduleDependency("first").build();

    Seed4JModulesGraph landscape = Seed4JModulesGraph.from(moduleResources(firstModule, secondModule));

    assertThat(landscape.levels().get())
      .usingRecursiveFieldByFieldElementComparator()
      .containsExactly(graphLevel(noDependencyGraphModule("first")), graphLevel(oneModuleDependencyGraphModule("second", "first")));
  }

  @Test
  void shouldBuildTwoLevelsLandscapeFromTwoModulesWithModuleDependencyInsideAFeature() {
    Seed4JModuleResource firstModule = defaultModuleResourceBuilder().slug("first").feature("root").build();
    Seed4JModuleResource secondModule = defaultModuleResourceBuilder().slug("second").moduleDependency("first").build();

    Seed4JModulesGraph landscape = Seed4JModulesGraph.from(moduleResources(firstModule, secondModule));

    assertThat(landscape.levels().get())
      .usingRecursiveFieldByFieldElementComparator()
      .containsExactly(
        graphLevel(graphFeature("root", noDependencyGraphModule("first"))),
        graphLevel(oneModuleDependencyGraphModule("second", "first"))
      );
  }

  @Test
  void shouldBuildThreeLevelsLandscapeFromFourModules() {
    Seed4JModuleResource firstModule = defaultModuleResourceBuilder().slug("first").build();
    Seed4JModuleResource secondModule = defaultModuleResourceBuilder().slug("second").feature("my-feature").build();
    Seed4JModuleResource thirdModule = defaultModuleResourceBuilder().slug("third").feature("my-feature").moduleDependency("first").build();
    Seed4JModuleResource forthModule = defaultModuleResourceBuilder().slug("forth").featureDependency("my-feature").build();

    Seed4JModulesGraph landscape = Seed4JModulesGraph.from(moduleResources(forthModule, secondModule, thirdModule, firstModule));

    assertThat(landscape.levels().get())
      .usingRecursiveFieldByFieldElementComparator()
      .containsExactly(
        graphLevel(noDependencyGraphModule("first")),
        graphLevel(graphFeature("my-feature", noDependencyGraphModule("second"), oneModuleDependencyGraphModule("third", "first"))),
        graphLevel(
          Seed4JGraphModule.builder()
            .module("forth")
            .operation("operation")
            .propertiesDefinition(propertiesDefinition())
            .rank(RANK_D)
            .dependencies(List.of(new Seed4JFeatureDependency(new Seed4JFeatureSlug("my-feature"))))
        )
      );
  }

  @Test
  void shouldKeepNestedDependencies() {
    Seed4JModuleResource firstModule = defaultModuleResourceBuilder().slug("first").build();
    Seed4JModuleResource secondModule = defaultModuleResourceBuilder().slug("second").moduleDependency("first").build();
    Seed4JModuleResource thirdModule = defaultModuleResourceBuilder()
      .slug("third")
      .moduleDependency("second")
      .moduleDependency("first")
      .build();

    Seed4JModulesGraph graph = Seed4JModulesGraph.from(moduleResources(firstModule, secondModule, thirdModule));

    Seed4JGraphModule third = (Seed4JGraphModule) graph.levels().stream().toList().get(2).elements().iterator().next();
    assertThat(third.dependencies().orElseThrow().stream().map(Seed4JLandscapeDependency::slug)).containsExactlyInAnyOrder(
      moduleSlug("second"),
      moduleSlug("first")
    );
  }

  @Test
  void shouldSortModulesByDependencyLevel() {
    Seed4JModuleResource root = defaultModuleResourceBuilder().slug("root").build();
    Seed4JModuleResource second = defaultModuleResourceBuilder().slug("second").moduleDependency("root").build();
    Seed4JModuleResource other = defaultModuleResourceBuilder().slug("other").moduleDependency("root").build();
    Seed4JModuleResource third = defaultModuleResourceBuilder().slug("third").moduleDependency("second").build();

    Seed4JModulesGraph graph = Seed4JModulesGraph.from(moduleResources(third, other, second, root));

    assertThat(graph.sort(List.of(moduleSlug("third"), moduleSlug("second"), moduleSlug("root"), moduleSlug("other")))).containsExactly(
      moduleSlug("root"),
      moduleSlug("other"),
      moduleSlug("second"),
      moduleSlug("third")
    );
  }

  @Test
  void shouldSortModuleInApplicableOrder() {
    Seed4JModuleResource firstModule = defaultModuleResourceBuilder().slug("first").build();
    Seed4JModuleResource secondModule = defaultModuleResourceBuilder().slug("second").feature("test").moduleDependency("first").build();

    Seed4JModulesGraph landscape = Seed4JModulesGraph.from(moduleResources(firstModule, secondModule));

    assertThat(landscape.sort(List.of(moduleSlug("second"), moduleSlug("first")))).containsExactly(
      moduleSlug("first"),
      moduleSlug("second")
    );
  }

  @Test
  void shouldSortInitAsFirstModule() {
    Seed4JModuleResource init = defaultModuleResourceBuilder().slug("init").build();
    Seed4JModuleResource root = defaultModuleResourceBuilder().slug("root").build();

    Seed4JModulesGraph landscape = Seed4JModulesGraph.from(moduleResources(root, init));

    assertThat(landscape.sort(List.of(moduleSlug("root"), moduleSlug("init")))).containsExactly(moduleSlug("init"), moduleSlug("root"));
  }

  @Test
  void shouldHaveMeaningfulToString() {
    assertThat(defaultModuleResource().toString()).contains("slug=", "apiDoc=", "description=");
    assertThat(noDependencyGraphModule("first").toString()).contains("Seed4JGraphModule[module=");
  }
}
