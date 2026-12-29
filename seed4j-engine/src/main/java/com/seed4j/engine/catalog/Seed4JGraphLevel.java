package com.seed4j.engine.catalog;

import com.seed4j.api.Seed4JSlug;
import com.seed4j.api.error.Assert;
import java.util.Collection;
import java.util.Collections;
import java.util.stream.Stream;

public record Seed4JGraphLevel(Collection<? extends Seed4JGraphElement> elements) {
  public Seed4JGraphLevel(Collection<? extends Seed4JGraphElement> elements) {
    Assert.notEmpty("elements", elements);

    this.elements = Collections.unmodifiableCollection(elements);
  }

  public Stream<Seed4JSlug> slugs() {
    return elements.stream().flatMap(Seed4JGraphElement::slugs);
  }
}
