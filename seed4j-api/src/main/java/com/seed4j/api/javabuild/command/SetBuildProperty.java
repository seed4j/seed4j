package com.seed4j.api.javabuild.command;

import com.seed4j.api.buildproperties.BuildProperty;
import com.seed4j.api.error.Assert;
import com.seed4j.api.javabuildprofile.BuildProfileId;
import java.util.Optional;

public record SetBuildProperty(BuildProperty property, Optional<BuildProfileId> buildProfile) implements JavaBuildCommand {
  public SetBuildProperty {
    Assert.notNull("property", property);
    Assert.notNull("buildProfile", buildProfile);
  }

  public SetBuildProperty(BuildProperty property) {
    this(property, Optional.empty());
  }

  public SetBuildProperty(BuildProperty property, BuildProfileId buildProfile) {
    this(property, Optional.of(buildProfile));
  }
}
