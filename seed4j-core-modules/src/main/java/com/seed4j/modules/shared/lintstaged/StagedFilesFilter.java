package com.seed4j.modules.shared.lintstaged;

import com.seed4j.api.error.Assert;

public record StagedFilesFilter(String filter) {
  public StagedFilesFilter {
    Assert.notBlank("filter", filter);
  }

  @Override
  public String toString() {
    return filter;
  }
}
