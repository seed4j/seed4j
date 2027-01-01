package com.seed4j.engine.catalog;

import com.seed4j.api.Seed4JSlug;
import com.seed4j.engine.Seed4JSourceException;
import java.util.Collection;
import java.util.stream.Collectors;

final class InvalidModulesGraphException extends Seed4JSourceException {

  private InvalidModulesGraphException(Seed4JExceptionBuilder builder) {
    super(builder);
  }

  static InvalidModulesGraphException duplicatedSlug(String slug) {
    return new InvalidModulesGraphException(
      technical(ModulesGraphErrorKey.DUPLICATED_SLUG).message(buildDuplicatedSlugMessage(slug)).addParameter("slug", slug)
    );
  }

  private static String buildDuplicatedSlugMessage(String slug) {
    return new StringBuilder()
      .append("Can't share a slug between a feature and a module, slug \"")
      .append(slug)
      .append("\" is duplicated")
      .toString();
  }

  static InvalidModulesGraphException unknownDependency(Collection<Seed4JSlug> knownSlugs, Collection<Seed4JSlug> remainingElements) {
    return new InvalidModulesGraphException(
      technical(ModulesGraphErrorKey.UNKNOWN_DEPENDENCY).message(buildUnknownDependencyMessage(knownSlugs, remainingElements))
    );
  }

  private static String buildUnknownDependencyMessage(Collection<Seed4JSlug> knownSlugs, Collection<Seed4JSlug> remainingElements) {
    return new StringBuilder()
      .append("Can't build landscape this happens if you have an unknown dependency or circular dependencies. Known elements: ")
      .append(displayableSlugs(knownSlugs))
      .append(" and trying to find element with all known dependencies in: ")
      .append(displayableSlugs(remainingElements))
      .toString();
  }

  private static String displayableSlugs(Collection<Seed4JSlug> slugs) {
    return slugs.stream().map(Seed4JSlug::get).collect(Collectors.joining(", "));
  }

  public static InvalidModulesGraphException missingRootElement() {
    return new InvalidModulesGraphException(
      technical(ModulesGraphErrorKey.MISSING_ROOT_ELEMENT).message("Can't build landscape, can't find any root element")
    );
  }

  static InvalidModulesGraphException noModules() {
    return new InvalidModulesGraphException(
      technical(ModulesGraphErrorKey.NO_MODULES).message("No module found: no module source provides modules, or all of them are hidden")
    );
  }
}
