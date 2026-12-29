package com.seed4j.engine.catalog;

import static com.seed4j.api.resource.Seed4JModuleRank.*;
import static com.seed4j.engine.catalog.Seed4JModulesResourceFixture.*;

import com.seed4j.api.Seed4JFeatureSlug;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.moduledependency.Seed4JLandscapeDependency;
import com.seed4j.api.moduledependency.Seed4JModuleDependency;
import com.seed4j.api.resource.Seed4JModuleResource;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

public final class Seed4JModulesGraphFixture {

  private Seed4JModulesGraphFixture() {}

  public static Seed4JModulesResources moduleResources(Seed4JModuleResource... resources) {
    return new Seed4JModulesResources(List.of(resources), emptyHiddenModules());
  }

  public static Seed4JGraphModule noDependencyGraphModule(String slug) {
    return Seed4JGraphModule.builder()
      .module(slug)
      .operation("operation")
      .propertiesDefinition(propertiesDefinition())
      .rank(RANK_D)
      .withoutDependencies();
  }

  public static Seed4JGraphModule oneModuleDependencyGraphModule(String slug, String dependency) {
    return Seed4JGraphModule.builder()
      .module(slug)
      .operation("operation")
      .propertiesDefinition(propertiesDefinition())
      .rank(RANK_D)
      .dependencies(graphModuleDependencies(dependency));
  }

  public static Seed4JGraphLevel graphLevel(Seed4JGraphElement... elements) {
    return new Seed4JGraphLevel(List.of(elements));
  }

  public static Seed4JGraphFeature graphFeature(String slug, Seed4JGraphModule... modules) {
    return new Seed4JGraphFeature(new Seed4JFeatureSlug(slug), List.of(modules));
  }

  public static Collection<Seed4JLandscapeDependency> graphModuleDependencies(String... modules) {
    return Stream.of(modules).map(Seed4JModuleSlug::new).map(toModuleDependency()).toList();
  }

  private static Function<Seed4JModuleSlug, Seed4JLandscapeDependency> toModuleDependency() {
    return Seed4JModuleDependency::new;
  }
}
