package com.seed4j.api.startupcommand;

import com.seed4j.api.error.Assert;

public record DockerComposeFile(String path) {
  public DockerComposeFile {
    Assert.notBlank("path", path);
  }
}
