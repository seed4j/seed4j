package com.seed4j.api.docker;

import com.seed4j.api.error.ErrorKey;

enum DockerErrorKey implements ErrorKey {
  UNKNOWN_DOCKER_IMAGE("unknown-docker-image");

  private final String key;

  DockerErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
