package com.seed4j.server.statistic.domain;

import com.seed4j.api.error.Assert;

public record Module(String slug) {
  public Module {
    Assert.field("slug", slug).notBlank().maxLength(255);
  }
}
