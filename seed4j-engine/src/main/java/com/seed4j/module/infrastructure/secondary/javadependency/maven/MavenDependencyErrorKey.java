package com.seed4j.module.infrastructure.secondary.javadependency.maven;

import com.seed4j.api.error.ErrorKey;

enum MavenDependencyErrorKey implements ErrorKey {
  MALFORMED_ADDITIONAL_INFORMATION("malformed-java-dependency-additional-information"),
  MISSING_PROFILE("missing-maven-profile"),
  INVALID_POM("invalid-pom-file");

  private final String key;

  MavenDependencyErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
