package com.seed4j.engine.nodejs;

import com.seed4j.api.error.Seed4JException;
import com.seed4j.engine.shared.ExcludeFromGeneratedCodeCoverage;

@ExcludeFromGeneratedCodeCoverage
class NodePackagesInstallException extends Seed4JException {

  public NodePackagesInstallException(String message) {
    super(technical(NodeErrorKey.INSTALL_ERROR).message(message));
  }

  public NodePackagesInstallException(String message, Throwable cause) {
    super(technical(NodeErrorKey.INSTALL_ERROR).message(message).cause(cause));
  }
}
