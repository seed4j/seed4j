package com.seed4j.api.resource;

import com.seed4j.api.error.Assert;

public record Seed4JModuleOperation(String operation) {
  public Seed4JModuleOperation {
    Assert.notBlank("operation", operation);
  }

  public String get() {
    return operation();
  }

  @Override
  public String toString() {
    return operation();
  }
}
