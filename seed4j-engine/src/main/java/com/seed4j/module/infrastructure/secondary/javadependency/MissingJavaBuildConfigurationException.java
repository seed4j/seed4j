package com.seed4j.module.infrastructure.secondary.javadependency;

import com.seed4j.api.error.GeneratorException;
import com.seed4j.api.properties.Seed4JProjectFolder;

class MissingJavaBuildConfigurationException extends GeneratorException {

  public MissingJavaBuildConfigurationException(Seed4JProjectFolder folder) {
    super(
      badRequest(JavaDependencyErrorKey.MISSING_BUILD_CONFIGURATION).message(buildMessage(folder)).addParameter("folder", folder.get())
    );
  }

  private static String buildMessage(Seed4JProjectFolder folder) {
    return "Can't find any java build tool configuration in %s".formatted(folder.get());
  }
}
