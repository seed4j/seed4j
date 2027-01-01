package com.seed4j.engine;

import com.seed4j.api.Seed4JModule;
import com.seed4j.engine.Seed4JDeclaredSource.LocalSource;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.source.LocatedSource;
import com.seed4j.engine.source.Seed4JModuleSources;
import com.seed4j.engine.source.Seed4JSourcesVersions;
import com.seed4j.engine.sourcesresolution.ResolvedSource;
import com.seed4j.engine.sourcesresolution.SourcesResolvers;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * The module sources (the declared ones, else the ones of the thread class loader) and the versions of their
 * dependencies, read once.
 */
record EngineSources(Seed4JModuleSources sources, Seed4JSourcesVersions versions) {
  static EngineSources of(@Nullable List<Seed4JDeclaredSource> declared, Seed4JSourcesResolution resolution) {
    Seed4JModuleSources sources =
      declared == null
        ? Seed4JModuleSources.load(Thread.currentThread().getContextClassLoader())
        : Seed4JModuleSources.loaded(located(declared, resolution), Seed4JModule.class.getClassLoader());

    return new EngineSources(sources, new Seed4JSourcesVersions(sources));
  }

  /**
   * The sources to load, in declaration order: a coordinate gives the sources resolved from it (several for an
   * aggregator, none when they are already given by an earlier declaration).
   */
  private static List<LocatedSource> located(List<Seed4JDeclaredSource> declared, Seed4JSourcesResolution resolution) {
    Map<MavenSource, List<ResolvedSource>> resolved = resolved(declared, resolution)
      .stream()
      .collect(Collectors.groupingBy(ResolvedSource::declared, LinkedHashMap::new, Collectors.toList()));

    return declared
      .stream()
      .flatMap(
        source ->
          switch (source) {
            case LocalSource(Path location, List<Path> dependencies) -> Stream.of(LocatedSource.local(location, dependencies));
            case MavenSource maven -> Optional.ofNullable(resolved.remove(maven)).orElse(List.of()).stream().map(EngineSources::located);
          }
      )
      .toList();
  }

  private static List<ResolvedSource> resolved(List<Seed4JDeclaredSource> declared, Seed4JSourcesResolution resolution) {
    List<MavenSource> coordinates = declared.stream().filter(MavenSource.class::isInstance).map(MavenSource.class::cast).toList();

    if (coordinates.isEmpty()) {
      return List.of();
    }

    return SourcesResolvers.resolver(resolution).resolve(coordinates);
  }

  private static LocatedSource located(ResolvedSource resolved) {
    return LocatedSource.resolved(resolved.source().toString(), resolved.jar(), resolved.dependencies());
  }
}
