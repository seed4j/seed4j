package com.seed4j.engine.javabuild.maven;

import com.seed4j.api.error.Seed4JException;
import com.seed4j.api.javabuildprofile.BuildProfileId;

class MissingMavenProfileException extends Seed4JException {

  public MissingMavenProfileException(BuildProfileId profileId) {
    super(userInput(MavenDependencyErrorKey.MISSING_PROFILE).message("Your pom.xml file does not contain the profile " + profileId));
  }
}
