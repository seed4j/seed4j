package com.seed4j.api.buildproperties;

import com.seed4j.api.error.Assert;

public record BuildProperty(PropertyKey key, PropertyValue value) {
  public BuildProperty {
    Assert.notNull("key", key);
    Assert.notNull("value", value);
  }
}
