package com.seed4j.server.module.infrastructure.primary;

import com.seed4j.api.Seed4JSlug;
import com.seed4j.api.moduledependency.Seed4JLandscapeDependency;
import com.seed4j.engine.catalog.Seed4JGraphDependencies;
import com.seed4j.engine.catalog.Seed4JGraphElement;
import com.seed4j.engine.catalog.Seed4JGraphFeature;
import com.seed4j.engine.catalog.Seed4JGraphLevel;
import com.seed4j.engine.catalog.Seed4JGraphLevels;
import com.seed4j.engine.catalog.Seed4JGraphModule;
import com.seed4j.engine.catalog.Seed4JModulesGraph;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * The landscape shown to the users: the levels of the modules graph, where a module only shows the dependencies that its
 * other dependencies do not already bring, and where the elements of a level are sorted by their number of links.
 */
final class Seed4JLandscape {

  private final Seed4JGraphLevels levels;

  private Seed4JLandscape(Seed4JGraphLevels levels) {
    this.levels = levels;
  }

  static Seed4JLandscape from(Seed4JModulesGraph graph) {
    return new Seed4JLandscape(graph.levels()).withoutNestedDependencies().sorted();
  }

  private Seed4JLandscape withoutNestedDependencies() {
    return new Seed4JLandscape(new Seed4JGraphLevels(nestedDependenciesFreeLevels()));
  }

  private List<Seed4JGraphLevel> nestedDependenciesFreeLevels() {
    return levels.stream().map(toLevelsWithoutNestedDependencies()).toList();
  }

  private Function<Seed4JGraphLevel, Seed4JGraphLevel> toLevelsWithoutNestedDependencies() {
    return level -> new Seed4JGraphLevel(level.elements().stream().map(this::toElementWithoutNestedDependencies).toList());
  }

  private Seed4JGraphElement toElementWithoutNestedDependencies(Seed4JGraphElement element) {
    return switch (element) {
      case Seed4JGraphModule module -> moduleWithoutNestedDependencies(module);
      case Seed4JGraphFeature feature -> feature;
    };
  }

  private Seed4JGraphModule moduleWithoutNestedDependencies(Seed4JGraphModule module) {
    List<Seed4JLandscapeDependency> knownDependencies = knownDependencies(module);

    return Seed4JGraphModule.builder()
      .module(module.slug())
      .operation(module.operation())
      .propertiesDefinition(module.propertiesDefinition())
      .rank(module.rank())
      .dependencies(dependenciesWithoutNested(module, knownDependencies));
  }

  private List<Seed4JLandscapeDependency> knownDependencies(Seed4JGraphModule module) {
    return module.dependencies().map(toKnownDependencies()).orElse(List.of());
  }

  private Function<Seed4JGraphDependencies, List<Seed4JLandscapeDependency>> toKnownDependencies() {
    return dependencies ->
      dependencies
        .stream()
        .flatMap(dependency -> allDependenciesOf(dependency.slug()))
        .toList();
  }

  private List<Seed4JLandscapeDependency> dependenciesWithoutNested(
    Seed4JGraphModule module,
    List<Seed4JLandscapeDependency> knownDependencies
  ) {
    return module.dependencies().map(toDependenciesWithoutNested(knownDependencies)).orElse(List.of());
  }

  private Function<Seed4JGraphDependencies, List<Seed4JLandscapeDependency>> toDependenciesWithoutNested(
    List<Seed4JLandscapeDependency> knownDependencies
  ) {
    return dependencies ->
      dependencies
        .stream()
        .filter(dependency -> !knownDependencies.contains(dependency))
        .toList();
  }

  private Stream<Seed4JLandscapeDependency> allDependenciesOf(Seed4JSlug slug) {
    return levels
      .stream()
      .flatMap(level -> level.elements().stream())
      .filter(element -> element.slug().equals(slug))
      .flatMap(element -> element.dependencies().map(Seed4JGraphDependencies::stream).orElse(Stream.of()));
  }

  private Seed4JLandscape sorted() {
    return new Seed4JLandscape(new Seed4JGraphLevels(levels.stream().map(toSortedLevel()).toList()));
  }

  private Function<Seed4JGraphLevel, Seed4JGraphLevel> toSortedLevel() {
    Comparator<Seed4JGraphElement> levelComparator = Comparator.comparing(this::linksCount).thenComparing(element -> element.slug().get());

    return level -> new Seed4JGraphLevel(level.elements().stream().sorted(levelComparator).toList());
  }

  private long linksCount(Seed4JGraphElement element) {
    return switch (element) {
      case Seed4JGraphFeature feature -> featureLinksCount(feature);
      case Seed4JGraphModule module -> moduleLinksCount(module);
    };
  }

  private long featureLinksCount(Seed4JGraphFeature feature) {
    return elementDependantModulesCount(feature) + dependantModulesCount(feature);
  }

  private long dependantModulesCount(Seed4JGraphFeature feature) {
    return feature.modules().stream().mapToLong(this::moduleLinksCount).sum();
  }

  private long moduleLinksCount(Seed4JGraphModule module) {
    return elementDependantModulesCount(module) + dependenciesCount(module);
  }

  private long elementDependantModulesCount(Seed4JGraphElement element) {
    return levels
      .stream()
      .flatMap(level -> level.elements().stream())
      .filter(Seed4JGraphModule.class::isInstance)
      .map(Seed4JGraphModule.class::cast)
      .flatMap(toDependencies())
      .filter(dependency -> dependency.slug().equals(element.slug()))
      .count();
  }

  private Function<Seed4JGraphModule, Stream<Seed4JLandscapeDependency>> toDependencies() {
    return graphModule -> graphModule.dependencies().map(Seed4JGraphDependencies::stream).orElse(Stream.of());
  }

  private long dependenciesCount(Seed4JGraphModule module) {
    return module.dependencies().map(Seed4JGraphDependencies::count).orElse(0L);
  }

  Seed4JGraphLevels levels() {
    return levels;
  }
}
