package com.seed4j.api.javabuild;

import com.seed4j.api.error.Assert;

public record GroupId(String groupId) {
  public GroupId {
    Assert.notBlank("groupId", groupId);
  }

  public String get() {
    return groupId();
  }

  @Override
  public String toString() {
    return groupId();
  }
}
