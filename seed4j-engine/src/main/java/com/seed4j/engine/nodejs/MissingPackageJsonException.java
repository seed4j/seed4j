package com.seed4j.engine.nodejs;

import com.seed4j.api.error.Seed4JException;
import com.seed4j.api.properties.Seed4JProjectFolder;

class MissingPackageJsonException extends Seed4JException {

  public MissingPackageJsonException(Seed4JProjectFolder folder) {
    super(userInput(NodeErrorKey.MISSING_PACKAGE_JSON).message(buildMessage(folder)).addParameter("folder", folder.get()));
  }

  private static String buildMessage(Seed4JProjectFolder folder) {
    return "package.json is missing in %s, can't apply module".formatted(folder.get());
  }
}
