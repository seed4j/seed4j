package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourceVersions.MavenSourceVersions;
import com.seed4j.engine.Seed4JSourcesResolution;
import eu.maveniverse.maven.mima.context.Context;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.resolution.VersionRangeRequest;
import org.eclipse.aether.resolution.VersionRangeResult;
import org.eclipse.aether.transfer.MetadataNotFoundException;
import org.eclipse.aether.version.Version;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class MimaSourcesVersionsReader implements SourcesVersionsReader {

  private static final Logger log = LoggerFactory.getLogger(MimaSourcesVersionsReader.class);
  private static final Pattern RELEASE = Pattern.compile("\\d++(?:\\.\\d++)*+");
  private static final String SNAPSHOT = "-SNAPSHOT";

  private final Seed4JSourcesResolution options;
  private final Seed4JApiVersion host;

  MimaSourcesVersionsReader(Seed4JSourcesResolution options, Seed4JApiVersion host) {
    this.options = options;
    this.host = host;
  }

  @Override
  public List<MavenSourceVersions> versions(List<MavenSource> sources) {
    try (Context context = MimaContexts.freshMetadataContext(options)) {
      return sources
        .stream()
        .map(source -> versions(context, source))
        .toList();
    }
  }

  private MavenSourceVersions versions(Context context, MavenSource source) {
    List<String> candidates = newerReleases(context, source);

    String latest = candidates.isEmpty() ? source.version() : candidates.getFirst();
    String latestCompatible = candidates
      .stream()
      .filter(candidate -> compatible(context, source, candidate))
      .findFirst()
      .orElse(source.version());

    return new MavenSourceVersions(source, latest, latestCompatible);
  }

  private List<String> newerReleases(Context context, MavenSource source) {
    Artifact artifact = new DefaultArtifact(source.groupId(), source.artifactId(), "pom", "(" + source.version() + ",)");

    VersionRangeResult range;
    try {
      range = context
        .repositorySystem()
        .resolveVersionRange(context.repositorySystemSession(), new VersionRangeRequest(artifact, context.remoteRepositories(), null));
    } catch (RepositoryException e) {
      throw new UnresolvableSourceException(source, options.offline(), MimaContexts.repositories(context), e);
    }

    unreachableRepository(range).ifPresent(e -> {
      throw new UnresolvableSourceException(source, options.offline(), MimaContexts.repositories(context), e);
    });

    boolean releasesOnly = isRelease(source.version().replace(SNAPSHOT, ""));
    return range
      .getVersions()
      .reversed()
      .stream()
      .map(Version::toString)
      .filter(version -> !version.endsWith(SNAPSHOT))
      .filter(version -> !releasesOnly || isRelease(version))
      .toList();
  }

  /**
   * A repository that couldn't be read (not one without metadata for the source), when nothing was found online.
   */
  private Optional<Exception> unreachableRepository(VersionRangeResult range) {
    if (options.offline() || !range.getVersions().isEmpty()) {
      return Optional.empty();
    }

    return range
      .getExceptions()
      .stream()
      .filter(exception -> !(exception instanceof MetadataNotFoundException))
      .findFirst();
  }

  private static boolean isRelease(String version) {
    return RELEASE.matcher(version).matches();
  }

  /**
   * A version is compatible when it is built with a seed4j-api the engine accepts; an aggregator version when it groups
   * sources and all of them are compatible, at their own version.
   */
  private boolean compatible(Context context, MavenSource source, String version) {
    Artifact artifact = new DefaultArtifact(source.groupId(), source.artifactId(), "pom", version);

    try {
      Optional<List<MavenSource>> aggregated = MimaContexts.aggregated(
        context,
        new MavenSource(source.groupId(), source.artifactId(), version)
      );
      if (aggregated.isPresent()) {
        List<MavenSource> sources = aggregated.orElseThrow();

        return (
          !sources.isEmpty()
          && sources.stream().allMatch(aggregatedSource -> compatible(context, aggregatedSource, aggregatedSource.version()))
        );
      }

      Optional<Seed4JApiVersion> apiVersion = MimaContexts.apiVersion(context, artifact);
      if (apiVersion.isEmpty()) {
        log.warn("{}:{}:{} doesn't depend on seed4j-api, skipped", source.groupId(), source.artifactId(), version);
      }

      return apiVersion.map(host::accepts).orElse(false);
    } catch (RepositoryException | InvalidSeed4JApiVersionException e) {
      log.warn("Can't read the pom of {}:{}:{}, skipped: {}", source.groupId(), source.artifactId(), version, e.getMessage());

      return false;
    }
  }
}
