package com.seed4j.api.javabuild.command;

import com.seed4j.api.error.Assert;

public record AddGradleConfiguration(String configuration) implements JavaBuildCommand {
  public AddGradleConfiguration {
    Assert.notNull("configuration", configuration);
  }

  public String get() {
    return configuration;
  }
}
