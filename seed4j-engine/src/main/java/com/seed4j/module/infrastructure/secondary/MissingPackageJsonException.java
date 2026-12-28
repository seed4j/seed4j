package com.seed4j.module.infrastructure.secondary;

import com.seed4j.api.error.GeneratorException;
import com.seed4j.api.properties.Seed4JProjectFolder;

class MissingPackageJsonException extends GeneratorException {

  public MissingPackageJsonException(Seed4JProjectFolder folder) {
    super(badRequest(ModuleSecondaryErrorKey.MISSING_PACKAGE_JSON).message(buildMessage(folder)).addParameter("folder", folder.get()));
  }

  private static String buildMessage(Seed4JProjectFolder folder) {
    return "package.json is missing in %s, can't apply module".formatted(folder.get());
  }
}
