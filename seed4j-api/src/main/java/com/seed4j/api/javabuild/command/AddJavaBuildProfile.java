package com.seed4j.api.javabuild.command;

import com.seed4j.api.error.Assert;
import com.seed4j.api.javabuildprofile.BuildProfileActivation;
import com.seed4j.api.javabuildprofile.BuildProfileId;
import java.util.Optional;

public record AddJavaBuildProfile(BuildProfileId buildProfileId, Optional<BuildProfileActivation> activation) implements JavaBuildCommand {
  public AddJavaBuildProfile {
    Assert.notNull("buildProfileId", buildProfileId);
    Assert.notNull("activation", activation);
  }

  public AddJavaBuildProfile(BuildProfileId buildProfileId) {
    this(buildProfileId, Optional.empty());
  }

  public AddJavaBuildProfile(BuildProfileId buildProfileId, BuildProfileActivation activation) {
    this(buildProfileId, Optional.of(activation));
  }
}
