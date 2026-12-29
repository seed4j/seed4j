package com.seed4j.api.javaproperties;

import com.seed4j.api.error.Assert;
import java.util.Collection;

public record SpringFactories(Collection<SpringFactory> factories) {
  public SpringFactories {
    Assert.field("factories", factories).notNull().noNullElement();
  }

  public Collection<SpringFactory> get() {
    return factories();
  }
}
