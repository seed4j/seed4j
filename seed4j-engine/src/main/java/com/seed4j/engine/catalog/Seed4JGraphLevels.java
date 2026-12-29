package com.seed4j.engine.catalog;

import com.seed4j.api.Seed4JFeatureSlug;
import com.seed4j.api.Seed4JSlug;
import com.seed4j.api.error.Assert;
import com.seed4j.api.moduledependency.Seed4JLandscapeDependency;
import com.seed4j.api.resource.Seed4JModuleResource;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record Seed4JGraphLevels(Collection<Seed4JGraphLevel> levels) {
  public Seed4JGraphLevels(Collection<Seed4JGraphLevel> levels) {
    Assert.notEmpty("levels", levels);

    this.levels = Collections.unmodifiableCollection(levels);
  }

  static Seed4JGraphLevelsBuilder builder() {
    return new Seed4JGraphLevelsBuilder();
  }

  public Collection<Seed4JGraphLevel> get() {
    return levels();
  }

  public Stream<Seed4JGraphLevel> stream() {
    return levels().stream();
  }

  static class Seed4JGraphLevelsBuilder {

    private final Map<Seed4JFeatureSlug, Collection<Seed4JGraphModule>> features = new ConcurrentHashMap<>();
    private final Collection<Seed4JGraphModule> modules = new ArrayList<>();

    Seed4JGraphLevelsBuilder resources(Seed4JModulesResources resources) {
      Assert.notNull("resources", resources);

      resources.stream().forEach(this::append);

      return this;
    }

    private Seed4JGraphLevelsBuilder append(Seed4JModuleResource resource) {
      Assert.notNull("resource", resource);

      resource.organization().feature().ifPresentOrElse(addFeature(resource), addModule(resource));

      return this;
    }

    private Consumer<Seed4JFeatureSlug> addFeature(Seed4JModuleResource resource) {
      return feature -> features.computeIfAbsent(feature, newArrayList()).add(graphModule(resource));
    }

    private Function<Seed4JFeatureSlug, Collection<Seed4JGraphModule>> newArrayList() {
      return key -> new ArrayList<>();
    }

    private Runnable addModule(Seed4JModuleResource resource) {
      return () -> modules.add(graphModule(resource));
    }

    private static Seed4JGraphModule graphModule(Seed4JModuleResource resource) {
      return Seed4JGraphModule.builder()
        .module(resource.slug())
        .operation(resource.apiDoc().operation())
        .propertiesDefinition(resource.propertiesDefinition())
        .rank(resource.rank())
        .dependencies(resource.organization().dependencies());
    }

    public Seed4JGraphLevels build() {
      List<Seed4JGraphElement> elements = Stream.concat(features.entrySet().stream().map(toFeature()), modules.stream()).toList();
      Seed4JLandscapeLevelsDispatcher dispatcher = new Seed4JLandscapeLevelsDispatcher(elements);

      dispatcher.buildRoot();

      while (dispatcher.hasRemainingElements()) {
        dispatcher.dispatchNextLevel();
      }

      return new Seed4JGraphLevels(dispatcher.levels());
    }

    private Function<Entry<Seed4JFeatureSlug, Collection<Seed4JGraphModule>>, Seed4JGraphFeature> toFeature() {
      return entry -> new Seed4JGraphFeature(entry.getKey(), entry.getValue());
    }
  }

  private static final class Seed4JLandscapeLevelsDispatcher {

    private final List<Seed4JGraphLevel> levels = new ArrayList<>();
    private List<Seed4JGraphElement> elementsToDispatch;

    private Seed4JLandscapeLevelsDispatcher(List<Seed4JGraphElement> elements) {
      elementsToDispatch = elements;
    }

    private void buildRoot() {
      List<Seed4JGraphElement> rootElements = levelElements(withoutDependencies());

      if (rootElements.isEmpty()) {
        throw InvalidModulesGraphException.missingRootElement();
      }

      appendLevel(rootElements);
    }

    private Predicate<Seed4JGraphElement> withoutDependencies() {
      return element -> element.dependencies().isEmpty();
    }

    private boolean hasRemainingElements() {
      return !elementsToDispatch.isEmpty();
    }

    private void dispatchNextLevel() {
      Set<Seed4JSlug> knownSlugs = knownSlugs();
      List<Seed4JGraphElement> levelElements = levelElements(withAllKnownDependencies(knownSlugs));

      if (levelElements.isEmpty()) {
        throw InvalidModulesGraphException.unknownDependency(
          knownSlugs,
          elementsToDispatch.stream().map(Seed4JGraphElement::slug).toList()
        );
      }

      appendLevel(levelElements);
    }

    private List<Seed4JGraphElement> levelElements(Predicate<Seed4JGraphElement> condition) {
      return elementsToDispatch.stream().filter(condition).toList();
    }

    private Predicate<Seed4JGraphElement> withAllKnownDependencies(Set<Seed4JSlug> knownSlugs) {
      return element ->
        knownSlugs.containsAll(
          element.dependencies().stream().flatMap(Seed4JGraphDependencies::stream).map(Seed4JLandscapeDependency::slug).toList()
        );
    }

    private Set<Seed4JSlug> knownSlugs() {
      return levels.stream().flatMap(Seed4JGraphLevel::slugs).collect(Collectors.toSet());
    }

    private void appendLevel(List<Seed4JGraphElement> elements) {
      updateElementsToDispatch(elements);

      levels.add(new Seed4JGraphLevel(elements));
    }

    private void updateElementsToDispatch(List<Seed4JGraphElement> elements) {
      elementsToDispatch = elementsToDispatch
        .stream()
        .filter(element -> !elements.contains(element))
        .toList();
    }

    private Collection<Seed4JGraphLevel> levels() {
      return levels;
    }
  }
}
