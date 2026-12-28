package com.seed4j.api.postaction;

import com.seed4j.api.error.Assert;
import com.seed4j.api.properties.Seed4JProjectFolder;

public record Seed4JModuleExecutionContext(Seed4JProjectFolder projectFolder) {
  public Seed4JModuleExecutionContext {
    Assert.notNull("projectFolder", projectFolder);
  }
}
