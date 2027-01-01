package com.seed4j.engine.catalog;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.engine.Seed4JSourceException;
import com.seed4j.engine.source.Seed4JModuleSourceId;
import java.util.Collection;
import java.util.List;

class DuplicatedSlugException extends Seed4JSourceException {

  public DuplicatedSlugException(Seed4JModuleSlug slug, Collection<Seed4JModuleSourceId> sources) {
    super(technical(ModulesResourcesErrorKey.DUPLICATED_SLUG).message(buildMessage(slug, sources)));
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
