package com.seed4j.server.project.domain;

import com.seed4j.api.error.Assert;

public record ProjectPath(String path) {
  public ProjectPath {
    Assert.notBlank("path", path);
  }

  public String get() {
    return path();
  }
}
