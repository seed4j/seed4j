package com.seed4j.api.nodejs;

import com.seed4j.api.error.Assert;

public record NodePackagesVersionSource(String name) implements NodePackagesVersionSourceFactory {
  /**
   * Versions shared by all generated projects (Node.js, package managers, common tools).
   */
  public static final NodePackagesVersionSource COMMON = new NodePackagesVersionSource("common");

  public NodePackagesVersionSource {
    Assert.notBlank("name", name);
  }

  @Override
  public NodePackagesVersionSource build() {
    return this;
  }

  @Override
  public String toString() {
    return name;
  }
}
