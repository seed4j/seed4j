package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourceException;

class EmptyAggregatorException extends Seed4JSourceException {

  public EmptyAggregatorException(MavenSource aggregator) {
    super(
      technical(SourcesResolutionErrorKey.EMPTY_AGGREGATOR)
        .message("Module sources aggregator %s depends on no module source".formatted(aggregator))
        .addParameter("source", aggregator.toString())
    );
  }
}
