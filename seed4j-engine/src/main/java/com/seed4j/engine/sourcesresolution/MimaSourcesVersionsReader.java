package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourceVersions;
import com.seed4j.engine.Seed4JSourcesResolution;
import eu.maveniverse.maven.mima.context.Context;
import java.util.List;
import java.util.Optional;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.resolution.VersionRangeRequest;
import org.eclipse.aether.version.Version;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class MimaSourcesVersionsReader implements SourcesVersionsReader {

  private static final Logger log = LoggerFactory.getLogger(MimaSourcesVersionsReader.class);

  private final Seed4JSourcesResolution options;
  private final Seed4JApiVersion host;

  MimaSourcesVersionsReader(Seed4JSourcesResolution options, Seed4JApiVersion host) {
    this.options = options;
    this.host = host;
  }

  @Override
  public List<Seed4JSourceVersions> versions(List<MavenSource> sources) {
    try (Context context = MimaContexts.freshMetadataContext(options)) {
      return sources
        .stream()
        .map(source -> versions(context, source))
        .toList();
    }
  }

  private Seed4JSourceVersions versions(Context context, MavenSource source) {
    List<String> candidates = newerReleases(context, source);

    String latest = candidates.isEmpty() ? source.version() : candidates.getFirst();
    String latestCompatible = candidates
      .stream()
      .filter(candidate -> compatible(context, source, candidate))
      .findFirst()
      .orElse(source.version());

    return new Seed4JSourceVersions(source, latest, latestCompatible);
  }

  private List<String> newerReleases(Context context, MavenSource source) {
    Artifact artifact = new DefaultArtifact(source.groupId(), source.artifactId(), "pom", "(" + source.version() + ",)");

    try {
      return context
        .repositorySystem()
        .resolveVersionRange(context.repositorySystemSession(), new VersionRangeRequest(artifact, context.remoteRepositories(), null))
        .getVersions()
        .reversed()
        .stream()
        .map(Version::toString)
        .filter(version -> !version.endsWith("-SNAPSHOT"))
        .toList();
    } catch (RepositoryException e) {
      throw new UnresolvableSourceException(source, options.offline(), MimaContexts.repositories(context), e);
    }
  }

  private boolean compatible(Context context, MavenSource source, String version) {
    Artifact artifact = new DefaultArtifact(source.groupId(), source.artifactId(), "pom", version);

    try {
      Optional<Seed4JApiVersion> apiVersion = MimaContexts.apiVersion(context, artifact);
      if (apiVersion.isEmpty()) {
        log.warn("{}:{}:{} doesn't depend on seed4j-api, skipped", source.groupId(), source.artifactId(), version);
      }

      return apiVersion.map(host::accepts).orElse(false);
    } catch (RepositoryException e) {
      log.warn("Can't read the pom of {}:{}:{}, skipped: {}", source.groupId(), source.artifactId(), version, e.getMessage());

      return false;
    }
  }
}
