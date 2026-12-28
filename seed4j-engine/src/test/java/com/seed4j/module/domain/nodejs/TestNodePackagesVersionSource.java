package com.seed4j.module.domain.nodejs;

/**
 * npm versions sources of the frozen catalogs used by the engine tests.
 */
public enum TestNodePackagesVersionSource implements NodePackagesVersionSourceFactory {
  COMMON("common"),
  ANGULAR("angular"),
  REACT("react"),
  SVELTE("svelte"),
  VUE("vue");

  private final String source;

  TestNodePackagesVersionSource(String source) {
    this.source = source;
  }

  @Override
  public NodePackagesVersionSource build() {
    return new NodePackagesVersionSource(source);
  }
}
