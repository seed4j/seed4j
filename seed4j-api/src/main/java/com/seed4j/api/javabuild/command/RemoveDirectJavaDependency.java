package com.seed4j.api.javabuild.command;

import com.seed4j.api.error.Assert;
import com.seed4j.api.javabuildprofile.BuildProfileId;
import com.seed4j.api.javadependency.DependencyId;
import java.util.Optional;

public record RemoveDirectJavaDependency(DependencyId dependency, Optional<BuildProfileId> buildProfile) implements JavaBuildCommand {
  public RemoveDirectJavaDependency {
    Assert.notNull("dependency", dependency);
    Assert.notNull("buildProfile", buildProfile);
  }

  public RemoveDirectJavaDependency(DependencyId dependency) {
    this(dependency, Optional.empty());
  }

  public RemoveDirectJavaDependency(DependencyId dependency, BuildProfileId buildProfile) {
    this(dependency, Optional.of(buildProfile));
  }
}
