package com.seed4j.server.statistic.domain;

import com.seed4j.api.error.Assert;

public record Statistics(long appliedModules) {
  public Statistics {
    Assert.field("appliedModules", appliedModules).min(0);
  }
}
