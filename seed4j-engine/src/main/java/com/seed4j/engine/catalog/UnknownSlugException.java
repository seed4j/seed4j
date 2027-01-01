package com.seed4j.engine.catalog;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.Seed4JException;

class UnknownSlugException extends Seed4JException {

  public UnknownSlugException(Seed4JModuleSlug slug) {
    super(technical(ModulesResourcesErrorKey.UNKNOWN_SLUG).message(buildMessage(slug)).addParameter("slug", slug.get()));
  }

  private static String buildMessage(Seed4JModuleSlug slug) {
    return "Module %s does not exist".formatted(slug.get());
  }
}
