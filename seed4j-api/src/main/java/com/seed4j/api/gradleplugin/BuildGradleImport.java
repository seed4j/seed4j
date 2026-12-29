package com.seed4j.api.gradleplugin;

import com.seed4j.api.error.Assert;

public record BuildGradleImport(String gradleImport) {
  public BuildGradleImport {
    Assert.notBlank("gradleImport", gradleImport);
  }

  public String get() {
    return gradleImport();
  }
}
