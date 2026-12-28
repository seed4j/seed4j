package com.seed4j.api.packagejson;

import com.seed4j.api.error.Assert;

public record Script(ScriptKey key, ScriptCommand command) {
  public Script {
    Assert.notNull("key", key);
    Assert.notNull("command", command);
  }
}
