package com.seed4j.engine.javabuild.maven;

import com.seed4j.api.error.Seed4JException;

class InvalidPomException extends Seed4JException {

  public InvalidPomException() {
    super(
      userInput(MavenDependencyErrorKey.INVALID_POM).message(
        "Your pom.xml file is invalid, you have to define, at least, an artifact id for your project"
      )
    );
  }
}
