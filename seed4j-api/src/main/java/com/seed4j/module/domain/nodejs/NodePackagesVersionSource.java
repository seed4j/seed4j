package com.seed4j.module.domain.nodejs;

import com.seed4j.shared.error.domain.Assert;

public record NodePackagesVersionSource(String name) {
  /**
   * Versions shared by all generated projects (Node.js, package managers, common tools).
   */
  public static final NodePackagesVersionSource COMMON = new NodePackagesVersionSource("common");

  public NodePackagesVersionSource {
    Assert.notBlank("name", name);
  }

  @Override
  public String toString() {
    return name;
  }
}
