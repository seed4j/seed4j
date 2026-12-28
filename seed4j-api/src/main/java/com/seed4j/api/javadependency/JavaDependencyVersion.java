package com.seed4j.api.javadependency;

import com.seed4j.api.error.Assert;
import com.seed4j.api.javabuild.VersionSlug;

public record JavaDependencyVersion(VersionSlug slug, Version version) {
  public JavaDependencyVersion(String slug, String version) {
    this(new VersionSlug(slug), new Version(version));
  }

  public JavaDependencyVersion {
    Assert.notNull("slug", slug);
    Assert.notNull("version", version);
  }
}
