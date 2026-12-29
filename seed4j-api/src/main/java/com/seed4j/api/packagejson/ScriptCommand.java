package com.seed4j.api.packagejson;

import com.seed4j.api.error.Assert;

public record ScriptCommand(String command) {
  public ScriptCommand {
    Assert.notBlank("command", command);
  }

  public String get() {
    return command();
  }
}
