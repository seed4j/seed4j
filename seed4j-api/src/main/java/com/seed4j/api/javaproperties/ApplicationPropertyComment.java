package com.seed4j.api.javaproperties;

import com.seed4j.api.error.Assert;

public record ApplicationPropertyComment(ApplicationPropertiesFile file, PropertyKey key, Comment value) {
  public ApplicationPropertyComment {
    Assert.notNull("file", file);
    Assert.notNull("key", key);
    Assert.notNull("value", value);
  }
}
