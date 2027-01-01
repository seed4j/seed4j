package com.seed4j.engine.sourcesresolution;

import com.seed4j.api.error.ErrorKey;

enum SourcesResolutionErrorKey implements ErrorKey {
  DUPLICATED_SOURCE("duplicated-source"),
  EMPTY_AGGREGATOR("empty-aggregator"),
  INCOMPATIBLE_SOURCE("incompatible-source"),
  INVALID_SEED4J_API_VERSION("invalid-seed4j-api-version"),
  MISSING_SEED4J_API("missing-seed4j-api"),
  UNRESOLVABLE_SOURCE("unresolvable-source");

  private final String key;

  SourcesResolutionErrorKey(String key) {
    this.key = key;
  }

  @Override
  public String get() {
    return key;
  }
}
