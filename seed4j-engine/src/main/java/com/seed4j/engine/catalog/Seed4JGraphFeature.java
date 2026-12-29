package com.seed4j.engine.catalog;

import com.seed4j.api.Seed4JFeatureSlug;
import com.seed4j.api.Seed4JSlug;
import com.seed4j.api.error.Assert;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Stream;

public final class Seed4JGraphFeature implements Seed4JGraphElement {

  private final Seed4JFeatureSlug slug;
  private final Collection<Seed4JGraphModule> modules;
  private final Optional<Seed4JGraphDependencies> dependencies;

  public Seed4JGraphFeature(Seed4JFeatureSlug slug, Collection<Seed4JGraphModule> modules) {
    Assert.notNull("slug", slug);
    Assert.notNull("modules", modules);

    this.slug = slug;
    this.modules = modules;
    dependencies = buildDependencies();
  }

  private Optional<Seed4JGraphDependencies> buildDependencies() {
    return Seed4JGraphDependencies.of(
      modules().stream().map(Seed4JGraphModule::dependencies).flatMap(Optional::stream).flatMap(Seed4JGraphDependencies::stream).toList()
    );
  }

  @Override
  public Seed4JFeatureSlug slug() {
    return slug;
  }

  public Collection<Seed4JGraphModule> modules() {
    return modules;
  }

  @Override
  public Optional<Seed4JGraphDependencies> dependencies() {
    return dependencies;
  }

  @Override
  public Stream<Seed4JGraphModule> allModules() {
    return modules.stream();
  }

  @Override
  public Stream<Seed4JSlug> slugs() {
    return Stream.concat(Stream.of(slug()), allModules().map(Seed4JGraphModule::slug));
  }
}
