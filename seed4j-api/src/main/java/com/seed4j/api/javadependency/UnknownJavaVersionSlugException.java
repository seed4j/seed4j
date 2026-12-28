package com.seed4j.api.javadependency;

import com.seed4j.api.error.GeneratorException;
import com.seed4j.api.javabuild.VersionSlug;

class UnknownJavaVersionSlugException extends GeneratorException {

  public UnknownJavaVersionSlugException(VersionSlug slug) {
    super(
      internalServerError(JavaDependencyErrorKey.UNKNOWN_VERSION)
        .message(buildMessage(slug))
        .addParameter("versionSlug", slug.propertyName())
    );
  }

  private static String buildMessage(VersionSlug slug) {
    return new StringBuilder()
      .append("Can't find property ")
      .append(slug.propertyName())
      .append(", declare it in your dependencies versions files (Maven pom.xml or Gradle versions catalog)")
      .toString();
  }
}
