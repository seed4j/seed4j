package com.seed4j.engine.sourcesresolution;

import com.seed4j.api.error.ErrorKey;

enum SourcesResolutionErrorKey implements ErrorKey {
  INVALID_SEED4J_API_VERSION("invalid-seed4j-api-version");

  private final String key;

  SourcesResolutionErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
