package com.seed4j.engine.catalog;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.Seed4JSlug;
import com.seed4j.engine.Seed4JSourceException;
import com.seed4j.engine.source.Seed4JModuleSourceId;

class UnknownDependencyException extends Seed4JSourceException {

  public UnknownDependencyException(Seed4JModuleSlug module, Seed4JModuleSourceId source, Seed4JSlug dependency) {
    super(
      technical(ModulesResourcesErrorKey.UNKNOWN_DEPENDENCY)
        .message("Module %s of source %s depends on %s, which no source provides".formatted(module.get(), source.value(), dependency.get()))
        .addParameter("module", module.get())
        .addParameter("source", source.value())
        .addParameter("dependency", dependency.get())
    );
  }
}
