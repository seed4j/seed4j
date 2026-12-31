package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JSourcesResolution;
import eu.maveniverse.maven.mima.context.Context;
import eu.maveniverse.maven.mima.context.ContextOverrides;
import eu.maveniverse.maven.mima.context.ContextOverrides.UpdatePolicy;
import eu.maveniverse.maven.mima.runtime.standalonestatic.StandaloneStaticRuntime;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Collectors;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;

final class MimaContexts {

  static final String API_GROUP = "com.seed4j";
  static final String API_ARTIFACT = "seed4j-api";

  private MimaContexts() {}

  static Context context(Seed4JSourcesResolution options) {
    return new StandaloneStaticRuntime().create(overrides(options).build());
  }

  /**
   * A context reading the metadata of the repositories again at each request, to see the versions just published.
   */
  static Context freshMetadataContext(Seed4JSourcesResolution options) {
    return new StandaloneStaticRuntime().create(overrides(options).metadataUpdatePolicy(UpdatePolicy.ALWAYS).build());
  }

  private static ContextOverrides.Builder overrides(Seed4JSourcesResolution options) {
    ContextOverrides.Builder overrides = ContextOverrides.create()
      .withUserSettings(true)
      .withUserSettingsXmlOverride(options.settings())
      .offline(options.offline());

    Path localRepository = options.localRepository();
    if (localRepository != null) {
      overrides.withLocalRepositoryOverride(localRepository);
    }

    return overrides;
  }

  static boolean isSeed4JApi(Artifact artifact) {
    return API_GROUP.equals(artifact.getGroupId()) && API_ARTIFACT.equals(artifact.getArtifactId());
  }

  /**
   * The seed4j-api version the pom of the given artifact depends on (its effective model: properties and parents applied).
   */
  static Optional<Seed4JApiVersion> apiVersion(Context context, Artifact artifact) throws RepositoryException {
    return context
      .repositorySystem()
      .readArtifactDescriptor(
        context.repositorySystemSession(),
        new ArtifactDescriptorRequest(artifact, context.remoteRepositories(), null)
      )
      .getDependencies()
      .stream()
      .map(Dependency::getArtifact)
      .filter(MimaContexts::isSeed4JApi)
      .findFirst()
      .map(dependency -> Seed4JApiVersion.parse(dependency.getVersion()));
  }

  static String repositories(Context context) {
    return context
      .remoteRepositories()
      .stream()
      .map(repository -> repository.getId() + " (" + repository.getUrl() + ")")
      .collect(Collectors.joining(", "));
  }
}
