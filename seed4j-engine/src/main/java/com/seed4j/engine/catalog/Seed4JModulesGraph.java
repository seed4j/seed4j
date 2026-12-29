package com.seed4j.engine.catalog;

import com.seed4j.api.Seed4JFeatureSlug;
import com.seed4j.api.Seed4JModuleSlug;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class Seed4JModulesGraph {

  private final Seed4JGraphLevels levels;

  private Seed4JModulesGraph(Seed4JGraphLevels levels) {
    this.levels = levels;
  }

  public static Seed4JModulesGraph from(Seed4JModulesResources resources) {
    assertHasModules(resources);
    assertNoDuplicatedSlug(resources);

    return new Seed4JModulesGraph(Seed4JGraphLevels.builder().resources(resources).build());
  }

  private static void assertHasModules(Seed4JModulesResources resources) {
    if (resources.stream().findAny().isEmpty()) {
      throw InvalidModulesGraphException.noModules();
    }
  }

  private static void assertNoDuplicatedSlug(Seed4JModulesResources resources) {
    duplicatedSlug(resources).ifPresent(throwForDuplicatedSlug());
  }

  private static Optional<String> duplicatedSlug(Seed4JModulesResources resources) {
    List<String> featureSlugs = allFeatureSlugs(resources);

    return resources
      .stream()
      .map(resource -> resource.slug().get())
      .filter(featureSlugs::contains)
      .findFirst();
  }

  private static List<String> allFeatureSlugs(Seed4JModulesResources resources) {
    return resources
      .stream()
      .flatMap(resource -> resource.organization().feature().stream())
      .map(Seed4JFeatureSlug::get)
      .toList();
  }

  private static Consumer<String> throwForDuplicatedSlug() {
    return slug -> {
      throw InvalidModulesGraphException.duplicatedSlug(slug);
    };
  }

  public Collection<Seed4JModuleSlug> sort(Collection<Seed4JModuleSlug> modules) {
    return levels.stream().flatMap(toLevelModules(modules)).toList();
  }

  private Function<Seed4JGraphLevel, Stream<Seed4JModuleSlug>> toLevelModules(Collection<Seed4JModuleSlug> modules) {
    return level -> modules.stream().filter(inLevel(level)).sorted();
  }

  private Predicate<Seed4JModuleSlug> inLevel(Seed4JGraphLevel level) {
    return module ->
      level
        .elements()
        .stream()
        .flatMap(Seed4JGraphElement::allModules)
        .map(Seed4JGraphElement::slug)
        .anyMatch(levelElement -> levelElement.equals(module));
  }

  public Seed4JGraphLevels levels() {
    return levels;
  }
}
