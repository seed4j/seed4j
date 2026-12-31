package com.seed4j.modules.shared.readme;

import com.seed4j.api.error.Assert;

public record LocalEnvironment(String localEnvironment) {
  public LocalEnvironment {
    Assert.notBlank("localEnvironment", localEnvironment);
  }

  public String get() {
    return localEnvironment();
  }
}
