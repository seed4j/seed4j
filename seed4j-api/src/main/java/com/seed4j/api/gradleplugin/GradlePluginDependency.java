package com.seed4j.api.gradleplugin;

import com.seed4j.api.error.Assert;
import com.seed4j.api.javabuild.ArtifactId;
import com.seed4j.api.javabuild.GroupId;

public record GradlePluginDependency(GroupId groupId, ArtifactId artifactId) {
  public GradlePluginDependency {
    Assert.notNull("groupId", groupId);
    Assert.notNull("artifactId", artifactId);
  }
}
