package com.seed4j.api.moduledependency;

import com.seed4j.api.Seed4JFeatureSlug;
import com.seed4j.api.Seed4JSlug;
import com.seed4j.api.error.Assert;

public record Seed4JFeatureDependency(Seed4JFeatureSlug feature) implements Seed4JLandscapeDependency {
  public Seed4JFeatureDependency {
    Assert.notNull("feature", feature);
  }

  @Override
  public Seed4JSlug slug() {
    return feature();
  }

  @Override
  public Seed4JLandscapeElementType type() {
    return Seed4JLandscapeElementType.FEATURE;
  }
}
