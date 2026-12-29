package com.seed4j.engine.nodejs;

import com.seed4j.api.error.GeneratorException;
import com.seed4j.engine.shared.ExcludeFromGeneratedCodeCoverage;

@ExcludeFromGeneratedCodeCoverage
class NodePackagesInstallException extends GeneratorException {

  public NodePackagesInstallException(String message) {
    super(technical(NodeErrorKey.INSTALL_ERROR).message(message));
  }

  public NodePackagesInstallException(String message, Throwable cause) {
    super(technical(NodeErrorKey.INSTALL_ERROR).message(message).cause(cause));
  }
}
