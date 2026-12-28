package com.seed4j.api.docker;

import com.seed4j.api.error.Assert;
import java.util.Locale;

public record DockerImageName(String imageName) {
  public DockerImageName(String imageName) {
    Assert.notBlank("imageName", imageName);

    this.imageName = imageName.toLowerCase(Locale.ROOT);
  }

  public String get() {
    return imageName();
  }
}
