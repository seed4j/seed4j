package com.seed4j.engine.javabuild.gradle;

import com.seed4j.api.error.Seed4JException;
import com.seed4j.api.javabuildprofile.BuildProfileId;

class MissingGradleProfileException extends Seed4JException {

  public MissingGradleProfileException(BuildProfileId profileId) {
    super(
      userInput(GradleDependencyErrorKey.MISSING_PROFILE).message(
        "Your gradle project does not contain any profile-%s.gradle.kts precompiled script plugin".formatted(profileId)
      )
    );
  }
}
