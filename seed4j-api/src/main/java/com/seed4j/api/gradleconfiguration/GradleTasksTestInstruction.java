package com.seed4j.api.gradleconfiguration;

import com.seed4j.api.error.Assert;

record GradleTasksTestInstruction(String instruction) {
  public GradleTasksTestInstruction {
    Assert.notBlank("instruction", instruction);
  }

  public String get() {
    return instruction();
  }
}
