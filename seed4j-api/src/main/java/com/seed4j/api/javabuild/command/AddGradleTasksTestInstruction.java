package com.seed4j.api.javabuild.command;

import com.seed4j.api.error.Assert;

public record AddGradleTasksTestInstruction(String instruction) implements JavaBuildCommand {
  public AddGradleTasksTestInstruction {
    Assert.notNull("instruction", instruction);
  }

  public String get() {
    return instruction;
  }
}
