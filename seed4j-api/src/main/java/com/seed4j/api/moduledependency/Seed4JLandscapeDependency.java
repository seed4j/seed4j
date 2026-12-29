package com.seed4j.api.moduledependency;

import com.seed4j.api.Seed4JSlug;

public sealed interface Seed4JLandscapeDependency permits Seed4JFeatureDependency, Seed4JModuleDependency {
  Seed4JSlug slug();

  Seed4JLandscapeElementType type();
}
