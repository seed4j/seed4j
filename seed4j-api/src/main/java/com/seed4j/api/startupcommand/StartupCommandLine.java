package com.seed4j.api.startupcommand;

import com.seed4j.api.error.Assert;

public record StartupCommandLine(String commandLine) {
  public StartupCommandLine(String commandLine) {
    Assert.notBlank("commandLine", commandLine);
    this.commandLine = commandLine.trim();
  }

  public String get() {
    return commandLine();
  }
}
