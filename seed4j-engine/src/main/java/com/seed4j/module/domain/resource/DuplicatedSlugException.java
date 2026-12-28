package com.seed4j.module.domain.resource;

import com.seed4j.module.domain.Seed4JModuleSlug;
import com.seed4j.module.domain.source.Seed4JModuleSourceId;
import com.seed4j.shared.error.domain.GeneratorException;
import java.util.Collection;
import java.util.List;

class DuplicatedSlugException extends GeneratorException {

  public DuplicatedSlugException(Seed4JModuleSlug slug, Collection<Seed4JModuleSourceId> sources) {
    super(internalServerError(ResourceErrorKey.DUPLICATED_SLUG).message(buildMessage(slug, sources)));
  }

  private static String buildMessage(Seed4JModuleSlug slug, Collection<Seed4JModuleSourceId> sources) {
    List<String> distinctSources = sources.stream().map(Seed4JModuleSourceId::value).distinct().toList();

    if (distinctSources.size() == 1) {
      return "Module %s is provided several times by source %s, ensure that slugs are unique".formatted(
        slug.get(),
        distinctSources.getFirst()
      );
    }

    return "Module %s is provided by several sources (%s), ensure that slugs are unique".formatted(
      slug.get(),
      String.join(", ", distinctSources)
    );
  }
}
