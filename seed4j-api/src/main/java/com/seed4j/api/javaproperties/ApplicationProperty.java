package com.seed4j.api.javaproperties;

import com.seed4j.api.error.Assert;

public record ApplicationProperty(ApplicationPropertiesFile file, PropertyKey key, PropertyValue value) {
  public ApplicationProperty {
    Assert.notNull("file", file);
    Assert.notNull("key", key);
    Assert.notNull("value", value);
  }
}
