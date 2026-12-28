package com.seed4j.module.infrastructure.secondary.javadependency.maven;

import com.seed4j.api.error.GeneratorException;
import com.seed4j.api.javabuildprofile.BuildProfileId;

class MissingMavenProfileException extends GeneratorException {

  public MissingMavenProfileException(BuildProfileId profileId) {
    super(badRequest(MavenDependencyErrorKey.MISSING_PROFILE).message("Your pom.xml file does not contain the profile " + profileId));
  }
}
