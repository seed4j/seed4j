package com.seed4j.api.startupcommand;

import com.seed4j.api.error.Assert;

public record GradleStartupCommandLine(String commandLineParameters) implements Seed4JStartupCommand {
  public GradleStartupCommandLine {
    Assert.notNull("commandLineParameters", commandLineParameters);
  }

  @Override
  public StartupCommandLine commandLine() {
    return new StartupCommandLine("./gradlew " + commandLineParameters.trim());
  }
}
