package com.seed4j.server.project.domain;

import com.seed4j.api.error.ErrorKey;

enum ProjectErrorKey implements ErrorKey {
  UNKNOWN_PROJECT("unknown-project-folder");

  private final String key;

  ProjectErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
