package com.seed4j.module.domain.resource;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.GeneratorException;

class UnknownSlugException extends GeneratorException {

  public UnknownSlugException(Seed4JModuleSlug slug) {
    super(internalServerError(ModulesResourcesErrorKey.UNKNOWN_SLUG).message(buildMessage(slug)).addParameter("slug", slug.get()));
  }

  private static String buildMessage(Seed4JModuleSlug slug) {
    return "Module %s does not exist".formatted(slug.get());
  }
}
