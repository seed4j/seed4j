package com.seed4j.api.startupcommand;

import com.seed4j.api.error.Assert;

public record MavenStartupCommandLine(String commandLineParameters) implements Seed4JStartupCommand {
  public MavenStartupCommandLine {
    Assert.notNull("commandLineParameters", commandLineParameters);
  }

  @Override
  public StartupCommandLine commandLine() {
    return new StartupCommandLine("./mvnw " + commandLineParameters.trim());
  }
}
