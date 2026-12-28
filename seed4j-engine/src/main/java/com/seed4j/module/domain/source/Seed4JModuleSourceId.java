package com.seed4j.module.domain.source;

import com.seed4j.shared.error.domain.Assert;

/**
 * Identifies the source (jar or folder) that provided a module, its templates and its dependencies versions.
 */
public record Seed4JModuleSourceId(String value) {
  public static final Seed4JModuleSourceId UNKNOWN = new Seed4JModuleSourceId("unknown");

  public Seed4JModuleSourceId {
    Assert.notBlank("value", value);
  }

  @Override
  public String toString() {
    return value;
  }
}
