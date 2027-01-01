package com.seed4j.api;

import com.seed4j.api.error.Seed4JException;

class InvalidSeed4JSlugException extends Seed4JException {

  public InvalidSeed4JSlugException(String slug) {
    super(technical(ModuleErrorKey.INVALID_SLUG).message(buildMessage(slug)).addParameter("slug", slug));
  }

  private static String buildMessage(String slug) {
    return new StringBuilder()
      .append("The slug \"")
      .append(slug)
      .append("\" is invalid (blank, bad format, ...). Slug should be only lower case letters, numbers and hyphens (-)")
      .toString();
  }
}
