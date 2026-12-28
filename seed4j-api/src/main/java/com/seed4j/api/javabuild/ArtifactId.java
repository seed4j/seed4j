package com.seed4j.api.javabuild;

import com.seed4j.api.error.Assert;

public record ArtifactId(String artifactId) {
  public ArtifactId {
    Assert.notBlank("artifactId", artifactId);
  }

  public String get() {
    return artifactId();
  }

  @Override
  public String toString() {
    return artifactId();
  }
}
