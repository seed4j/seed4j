package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import java.util.List;

/**
 * Rejects the sources built with a seed4j-api the application can't run: checked on every resolution, the cached ones
 * included, since the application can change its seed4j-api.
 */
final class CompatibleSourcesResolver implements SourcesResolver {

  private final Seed4JApiVersion host;
  private final SourcesResolver resolver;

  CompatibleSourcesResolver(Seed4JApiVersion host, SourcesResolver resolver) {
    this.host = host;
    this.resolver = resolver;
  }

  @Override
  public List<ResolvedSource> resolve(List<MavenSource> sources) {
    List<ResolvedSource> resolved = resolver.resolve(sources);
    resolved
      .stream()
      .filter(source -> !host.accepts(source.apiVersion()))
      .findFirst()
      .ifPresent(source -> {
        throw new IncompatibleSourceException(source.source(), source.apiVersion(), host);
      });

    return resolved;
  }
}
