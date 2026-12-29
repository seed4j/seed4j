package com.seed4j.api.docker;

import com.seed4j.api.error.Assert;

public record DockerVersion(String version) {
  public DockerVersion {
    Assert.notBlank("version", version);
  }

  public String get() {
    return version();
  }
}
