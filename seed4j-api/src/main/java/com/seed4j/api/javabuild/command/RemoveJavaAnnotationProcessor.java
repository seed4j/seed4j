package com.seed4j.api.javabuild.command;

import com.seed4j.api.error.Assert;
import com.seed4j.api.javadependency.DependencyId;

public record RemoveJavaAnnotationProcessor(DependencyId dependency) implements JavaBuildCommand {
  public RemoveJavaAnnotationProcessor {
    Assert.notNull("dependency", dependency);
  }
}
