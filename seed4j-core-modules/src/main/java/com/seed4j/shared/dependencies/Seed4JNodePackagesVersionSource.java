package com.seed4j.shared.dependencies;

import com.seed4j.module.domain.nodejs.NodePackagesVersionSource;
import com.seed4j.module.domain.nodejs.NodePackagesVersionSourceFactory;

/**
 * The npm versions sources of seed4j-core-modules: one package.json per source, declared by
 * {@link Seed4JCoreDependenciesVersions}.
 */
public enum Seed4JNodePackagesVersionSource implements NodePackagesVersionSourceFactory {
  COMMON("common"),
  ANGULAR("angular"),
  REACT("react"),
  SVELTE("svelte"),
  VUE("vue");

  private final String source;

  Seed4JNodePackagesVersionSource(String source) {
    this.source = source;
  }

  @Override
  public NodePackagesVersionSource build() {
    return new NodePackagesVersionSource(source);
  }
}
