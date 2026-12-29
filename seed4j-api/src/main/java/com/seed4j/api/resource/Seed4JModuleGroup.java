package com.seed4j.api.resource;

import com.seed4j.api.error.Assert;
import java.util.List;

public record Seed4JModuleGroup(String group) {
  public Seed4JModuleGroup {
    Assert.field("group", group).notBlank().maxLength(50);
  }

  public String get() {
    return group();
  }

  public List<String> list() {
    return List.of(group());
  }

  @Override
  public String toString() {
    return group();
  }
}
