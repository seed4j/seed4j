package com.seed4j.engine.javabuild;

import com.seed4j.api.error.Seed4JException;
import com.seed4j.api.properties.Seed4JProjectFolder;

class MissingJavaBuildConfigurationException extends Seed4JException {

  public MissingJavaBuildConfigurationException(Seed4JProjectFolder folder) {
    super(userInput(JavaDependencyErrorKey.MISSING_BUILD_CONFIGURATION).message(buildMessage(folder)).addParameter("folder", folder.get()));
  }

  private static String buildMessage(Seed4JProjectFolder folder) {
    return "Can't find any java build tool configuration in %s".formatted(folder.get());
  }
}
