package com.seed4j.api.javabuild.command;

import com.seed4j.api.error.Assert;
import com.seed4j.api.javabuild.MavenBuildExtension;

public record AddMavenBuildExtension(MavenBuildExtension buildExtension) implements JavaBuildCommand {
  public AddMavenBuildExtension {
    Assert.notNull("buildExtension", buildExtension);
  }
}
