package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourcesResolution;
import eu.maveniverse.maven.mima.context.Context;
import eu.maveniverse.maven.mima.context.ContextOverrides;
import eu.maveniverse.maven.mima.runtime.standalonestatic.StandaloneStaticRuntime;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.graph.Exclusion;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;
import org.eclipse.aether.resolution.ArtifactResult;
import org.eclipse.aether.resolution.DependencyRequest;
import org.eclipse.aether.util.artifact.JavaScopes;
import org.eclipse.aether.util.filter.DependencyFilterUtils;

/**
 * Resolves the sources with MIMA, from the Maven settings and local repository of the options.
 */
final class MimaSourcesResolver implements SourcesResolver {

  private static final String API_GROUP = "com.seed4j";
  private static final String API_ARTIFACT = "seed4j-api";

  private final Seed4JSourcesResolution options;

  MimaSourcesResolver(Seed4JSourcesResolution options) {
    this.options = options;
  }

  @Override
  public List<ResolvedSource> resolve(List<MavenSource> sources) {
    try (Context context = new StandaloneStaticRuntime().create(overrides())) {
      return sources
        .stream()
        .map(source -> resolve(context, source))
        .toList();
    }
  }

  private ContextOverrides overrides() {
    ContextOverrides.Builder overrides = ContextOverrides.create()
      .withUserSettings(true)
      .withUserSettingsXmlOverride(options.settings())
      .offline(options.offline());

    Path localRepository = options.localRepository();
    if (localRepository != null) {
      overrides.withLocalRepositoryOverride(localRepository);
    }

    return overrides.build();
  }

  private ResolvedSource resolve(Context context, MavenSource source) {
    Artifact artifact = new DefaultArtifact(source.groupId(), source.artifactId(), "jar", source.version());

    try {
      List<Path> jars = jars(context, artifact);
      Seed4JApiVersion apiVersion = apiVersion(context, artifact, source);

      return new ResolvedSource(source, jars.getFirst(), jars.subList(1, jars.size()), apiVersion);
    } catch (RepositoryException e) {
      throw new UnresolvableSourceException(source, options.offline(), repositories(context), e);
    }
  }

  private static List<Path> jars(Context context, Artifact artifact) throws RepositoryException {
    Dependency root = new Dependency(artifact, JavaScopes.RUNTIME, false, List.of(new Exclusion(API_GROUP, API_ARTIFACT, "*", "*")));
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

  private static Seed4JApiVersion apiVersion(Context context, Artifact artifact, MavenSource source) throws RepositoryException {
    return context
      .repositorySystem()
      .readArtifactDescriptor(
        context.repositorySystemSession(),
        new ArtifactDescriptorRequest(artifact, context.remoteRepositories(), null)
      )
      .getDependencies()
      .stream()
      .map(Dependency::getArtifact)
      .filter(dependency -> API_GROUP.equals(dependency.getGroupId()) && API_ARTIFACT.equals(dependency.getArtifactId()))
      .findFirst()
      .map(dependency -> Seed4JApiVersion.parse(dependency.getVersion()))
      .orElseThrow(() -> new MissingSeed4JApiException(source));
  }

  private static String repositories(Context context) {
    return context
      .remoteRepositories()
      .stream()
      .map(repository -> repository.getId() + " (" + repository.getUrl() + ")")
      .collect(Collectors.joining(", "));
  }
}
