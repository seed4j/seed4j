package com.seed4j.api.javabuild.command;

import com.seed4j.api.error.Assert;
import com.seed4j.api.javadependency.JavaDependencyVersion;

public record SetVersion(JavaDependencyVersion version) implements JavaBuildCommand {
  public SetVersion {
    Assert.notNull("version", version);
  }

  public String property() {
    return version().slug().propertyName();
  }

  public String dependencyVersion() {
    return version().version().get();
  }
}
