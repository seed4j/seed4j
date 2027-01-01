package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourcesResolution;
import eu.maveniverse.maven.mima.context.Context;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.graph.Exclusion;
import org.eclipse.aether.resolution.ArtifactResult;
import org.eclipse.aether.resolution.DependencyRequest;
import org.eclipse.aether.util.artifact.JavaScopes;
import org.eclipse.aether.util.filter.DependencyFilterUtils;

/**
 * Resolves the sources with MIMA, from the Maven settings and local repository of the options.
 *
 * <p>
 * An aggregator (a coordinate with {@code pom} packaging) is resolved as the sources it groups, in their order. A
 * source reached through an aggregator is resolved only once: when it is already declared or reached, it is skipped, and
 * so is a declared source already reached through an aggregator. A coordinate declared twice is rejected.
 * </p>
 */
final class MimaSourcesResolver implements SourcesResolver {

  private final Seed4JSourcesResolution options;

  MimaSourcesResolver(Seed4JSourcesResolution options) {
    this.options = options;
  }

  @Override
  public List<ResolvedSource> resolve(List<MavenSource> sources) {
    try (Context context = MimaContexts.context(options)) {
      Resolution resolution = new Resolution(context);
      sources.forEach(resolution::declare);

      return resolution.resolved();
    }
  }

  private final class Resolution {

    private final Context context;
    private final Set<MavenSource> declared = new HashSet<>();
    private final Set<MavenSource> reached = new HashSet<>();
    private final List<ResolvedSource> resolved = new ArrayList<>();

    private Resolution(Context context) {
      this.context = context;
    }

    private void declare(MavenSource source) {
      if (!declared.add(source)) {
        throw new DuplicatedCoordinateException(source);
      }

      if (!reached.contains(source)) {
        add(source, source);
      }
    }

    private void add(MavenSource declaration, MavenSource source) {
      Optional<List<MavenSource>> aggregated = aggregated(source);

      if (aggregated.isEmpty()) {
        resolved.add(resolve(context, declaration, source));

        return;
      }

      List<MavenSource> children = aggregated.orElseThrow();
      if (children.isEmpty()) {
        throw new EmptyAggregatorException(source);
      }

      children
        .stream()
        .filter(child -> !declared.contains(child) && reached.add(child))
        .forEach(child -> add(declaration, child));
    }

    private Optional<List<MavenSource>> aggregated(MavenSource source) {
      try {
        return MimaContexts.aggregated(context, source);
      } catch (RepositoryException e) {
        throw new UnresolvableSourceException(source, options.offline(), MimaContexts.repositories(context), e);
      }
    }

    private List<ResolvedSource> resolved() {
      return List.copyOf(resolved);
    }
  }

  private ResolvedSource resolve(Context context, MavenSource declaration, MavenSource source) {
    Artifact artifact = new DefaultArtifact(source.groupId(), source.artifactId(), "jar", source.version());

    try {
      List<Path> jars = jars(context, artifact);
      Seed4JApiVersion apiVersion = MimaContexts.apiVersion(context, artifact).orElseThrow(() -> new MissingSeed4JApiException(source));

      return new ResolvedSource(declaration, source, jars.getFirst(), jars.subList(1, jars.size()), apiVersion);
    } catch (RepositoryException e) {
      throw new UnresolvableSourceException(source, options.offline(), MimaContexts.repositories(context), e);
    }
  }

  private static List<Path> jars(Context context, Artifact artifact) throws RepositoryException {
    Dependency root = new Dependency(
      artifact,
      JavaScopes.RUNTIME,
      false,
      List.of(new Exclusion(MimaContexts.API_GROUP, MimaContexts.API_ARTIFACT, "*", "*"))
    );
    DependencyRequest request = new DependencyRequest(
      new CollectRequest(root, context.remoteRepositories()),
      DependencyFilterUtils.classpathFilter(JavaScopes.RUNTIME)
    );

    List<Artifact> artifacts = context
      .repositorySystem()
      .resolveDependencies(context.repositorySystemSession(), request)
      .getArtifactResults()
      .stream()
      .map(ArtifactResult::getArtifact)
      .toList();

    return Stream.concat(
      artifacts.stream().filter(resolved -> isSame(resolved, artifact)),
      artifacts.stream().filter(resolved -> !isSame(resolved, artifact))
    )
      .map(Artifact::getPath)
      .toList();
  }

  private static boolean isSame(Artifact resolved, Artifact artifact) {
    return resolved.getGroupId().equals(artifact.getGroupId()) && resolved.getArtifactId().equals(artifact.getArtifactId());
  }
}
