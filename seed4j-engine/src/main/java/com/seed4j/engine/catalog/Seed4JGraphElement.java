package com.seed4j.engine.catalog;

import com.seed4j.api.Seed4JSlug;
import java.util.Optional;
import java.util.stream.Stream;

public sealed interface Seed4JGraphElement permits Seed4JGraphFeature, Seed4JGraphModule {
  Seed4JSlug slug();

  Optional<Seed4JGraphDependencies> dependencies();

  Stream<Seed4JGraphModule> allModules();

  Stream<Seed4JSlug> slugs();
}
