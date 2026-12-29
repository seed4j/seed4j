package com.seed4j.server.module.infrastructure.primary;

import static com.seed4j.engine.apply.Seed4JEngineFixture.featureSlug;
import static com.seed4j.engine.apply.Seed4JEngineFixture.moduleSlug;
import static com.seed4j.engine.catalog.Seed4JModulesGraphFixture.graphLevel;
import static com.seed4j.engine.catalog.Seed4JModulesGraphFixture.moduleResources;
import static com.seed4j.engine.catalog.Seed4JModulesGraphFixture.noDependencyGraphModule;
import static com.seed4j.engine.catalog.Seed4JModulesGraphFixture.oneModuleDependencyGraphModule;
import static com.seed4j.engine.catalog.Seed4JModulesResourceFixture.defaultModuleResourceBuilder;
import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.engine.catalog.Seed4JGraphElement;
import com.seed4j.engine.catalog.Seed4JGraphLevel;
import com.seed4j.engine.catalog.Seed4JModulesGraph;
import com.seed4j.server.UnitTest;
import java.util.Iterator;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JLandscapeTest {

  @Test
  void shouldSortLevelElements() {
    Seed4JModuleResource firstModule = defaultModuleResourceBuilder().slug("root").build();
    Seed4JModuleResource secondModule = defaultModuleResourceBuilder().slug("bsecond").moduleDependency("root").build();
    Seed4JModuleResource thirdModule = defaultModuleResourceBuilder().slug("athird").moduleDependency("root").build();
    Seed4JModuleResource forthModule = defaultModuleResourceBuilder().slug("forth").moduleDependency("root").feature("feat").build();
    Seed4JModuleResource fifthModule = defaultModuleResourceBuilder().slug("fifth").moduleDependency("root").feature("feat").build();

    Seed4JLandscape landscape = Seed4JLandscape.from(
      Seed4JModulesGraph.from(moduleResources(firstModule, secondModule, thirdModule, forthModule, fifthModule))
    );

    Iterator<Seed4JGraphLevel> iterator = landscape.levels().get().iterator();
    iterator.next();
    Seed4JGraphLevel firstLevel = iterator.next();
    assertThat(firstLevel.elements())
      .extracting(Seed4JGraphElement::slug)
      .containsExactly(moduleSlug("athird"), moduleSlug("bsecond"), featureSlug("feat"));
  }

  @Test
  void shouldRemoveNestedDependencies() {
    Seed4JModuleResource firstModule = defaultModuleResourceBuilder().slug("first").build();
    Seed4JModuleResource secondModule = defaultModuleResourceBuilder().slug("second").moduleDependency("first").build();
    Seed4JModuleResource thirdModule = defaultModuleResourceBuilder()
      .slug("third")
      .moduleDependency("second")
      .moduleDependency("first")
      .build();
    Seed4JModuleResource forthModule = defaultModuleResourceBuilder()
      .slug("forth")
      .moduleDependency("third")
      .moduleDependency("second")
      .moduleDependency("first")
      .build();

    Seed4JLandscape landscape = Seed4JLandscape.from(
      Seed4JModulesGraph.from(moduleResources(firstModule, secondModule, thirdModule, forthModule))
    );

    assertThat(landscape.levels().get())
      .usingRecursiveFieldByFieldElementComparator()
      .containsExactly(
        graphLevel(noDependencyGraphModule("first")),
        graphLevel(oneModuleDependencyGraphModule("second", "first")),
        graphLevel(oneModuleDependencyGraphModule("third", "second")),
        graphLevel(oneModuleDependencyGraphModule("forth", "third"))
      );
  }
}
