package com.seed4j.server.module.infrastructure.primary;

import com.seed4j.api.moduledependency.Seed4JLandscapeElementType;
import com.seed4j.engine.catalog.Seed4JGraphElement;
import com.seed4j.engine.catalog.Seed4JGraphFeature;
import com.seed4j.engine.catalog.Seed4JGraphModule;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Seed4JLandscapeElement", description = "An element in a landscape, can be either a module or a feature")
sealed interface RestSeed4JLandscapeElement permits RestSeed4JLandscapeModule, RestSeed4JLandscapeFeature {
  Seed4JLandscapeElementType getType();

  static RestSeed4JLandscapeElement from(Seed4JGraphElement element) {
    return switch (element) {
      case Seed4JGraphModule module -> RestSeed4JLandscapeModule.fromModule(module);
      case Seed4JGraphFeature feature -> RestSeed4JLandscapeFeature.fromFeature(feature);
    };
  }
}
