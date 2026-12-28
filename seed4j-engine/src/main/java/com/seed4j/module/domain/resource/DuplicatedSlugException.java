package com.seed4j.module.domain.resource;

import com.seed4j.module.domain.Seed4JModuleSlug;
import com.seed4j.module.domain.source.Seed4JModuleSourceId;
import com.seed4j.shared.error.domain.GeneratorException;
import java.util.Collection;
import java.util.stream.Collectors;

class DuplicatedSlugException extends GeneratorException {

  public DuplicatedSlugException(Seed4JModuleSlug slug, Collection<Seed4JModuleSourceId> sources) {
    super(
      internalServerError(ResourceErrorKey.DUPLICATED_SLUG).message(
        "Module %s is provided by several sources (%s), ensure that slugs are unique".formatted(
          slug.get(),
          sources.stream().map(Seed4JModuleSourceId::value).collect(Collectors.joining(", "))
        )
      )
    );
  }
}
