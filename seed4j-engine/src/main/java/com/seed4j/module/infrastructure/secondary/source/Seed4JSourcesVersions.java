package com.seed4j.module.infrastructure.secondary.source;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.seed4j.module.domain.docker.DockerImageVersion;
import com.seed4j.module.domain.docker.DockerImageVersions;
import com.seed4j.module.domain.docker.DockerImages;
import com.seed4j.module.domain.javadependency.JavaDependenciesVersions;
import com.seed4j.module.domain.javadependency.JavaDependencyVersion;
import com.seed4j.module.domain.nodejs.NodePackage;
import com.seed4j.module.domain.nodejs.NodePackagesVersionSource;
import com.seed4j.module.domain.nodejs.NodePackagesVersions;
import com.seed4j.module.domain.nodejs.NodeVersions;
import com.seed4j.module.domain.resource.Seed4JDependenciesVersions;
import com.seed4j.module.domain.source.Seed4JModuleSourceId;
import com.seed4j.shared.error.domain.Assert;
import com.seed4j.shared.error.domain.GeneratorException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The dependencies versions declared by the module sources, resolved for a module: the versions of its own source first,
 * then those of the other sources in discovery order.
 */
public final class Seed4JSourcesVersions {

  private static final Logger log = LoggerFactory.getLogger(Seed4JSourcesVersions.class);

  private final Seed4JModuleSources sources;
  private final Map<Seed4JModuleSourceId, SourceVersions> declared;
  private final Map<Seed4JModuleSourceId, JavaDependenciesVersions> javaVersions = new ConcurrentHashMap<>();
  private final Map<Seed4JModuleSourceId, NodeVersions> nodeVersions = new ConcurrentHashMap<>();
  private final Map<Seed4JModuleSourceId, DockerImages> dockerImages = new ConcurrentHashMap<>();

  public Seed4JSourcesVersions(Seed4JModuleSources sources) {
    Assert.notNull("sources", sources);

    this.sources = sources;
    this.declared = readDeclaredFiles(sources);
  }

  private static Map<Seed4JModuleSourceId, SourceVersions> readDeclaredFiles(Seed4JModuleSources sources) {
    Map<Seed4JModuleSourceId, SourceVersions> versions = new LinkedHashMap<>();

    sources.all().forEach(content -> {
      SourceVersions sourceVersions = new SourceVersions();
      content.versions().forEach(provider -> sourceVersions.read(content.source(), provider.get()));
      versions.put(content.source().id(), sourceVersions);
    });

    return versions;
  }

  public JavaDependenciesVersions java(Seed4JModuleSourceId own) {
    Assert.notNull("own", own);

    return javaVersions.computeIfAbsent(own, id -> new JavaDependenciesVersions(merge(id, SourceVersions::java, "Java version").values()));
  }

  public NodeVersions node(Seed4JModuleSourceId own) {
    Assert.notNull("own", own);

    return nodeVersions.computeIfAbsent(own, id -> {
      NodePackagesVersions.NpmPackagesVersionsBuilder builder = NodePackagesVersions.builder();
      merge(id, SourceVersions::npm, "npm package")
        .values()
        .forEach(version -> builder.put(version.source(), List.of(version.node())));
      NodePackagesVersions versions = builder.build();

      return () -> versions;
    });
  }

  public DockerImages docker(Seed4JModuleSourceId own) {
    Assert.notNull("own", own);

    return dockerImages.computeIfAbsent(own, id -> {
      DockerImageVersions versions = new DockerImageVersions(merge(id, SourceVersions::docker, "Docker image").values());

      return () -> versions;
    });
  }

  private <V> Map<String, V> merge(Seed4JModuleSourceId own, Function<SourceVersions, Map<String, V>> versionsOf, String kind) {
    Map<String, V> merged = new LinkedHashMap<>();
    Map<String, List<Declared<V>>> declaredByOthers = new LinkedHashMap<>();

    sources.prioritized(own).forEach(source ->
      versionsOf.apply(declaredBy(source.id())).forEach((key, version) -> {
        merged.putIfAbsent(key, version);
        if (!source.id().equals(own)) {
          declaredByOthers.computeIfAbsent(key, newKey -> new ArrayList<>()).add(new Declared<>(source, version));
        }
      })
    );

    warnAmbiguousVersions(own, versionsOf, kind, declaredByOthers);

    return merged;
  }

  private <V> void warnAmbiguousVersions(
    Seed4JModuleSourceId own,
    Function<SourceVersions, Map<String, V>> versionsOf,
    String kind,
    Map<String, List<Declared<V>>> declaredByOthers
  ) {
    Map<String, V> ownVersions = versionsOf.apply(declaredBy(own));

    declaredByOthers.forEach((key, declarations) -> {
      boolean ambiguous = declarations.stream().map(Declared::version).distinct().count() > 1;
      if (ambiguous && !ownVersions.containsKey(key)) {
        log.warn("{} {} has different versions in several sources, using the first one: {}", kind, key, describe(declarations));
      }
    });
  }

  private SourceVersions declaredBy(Seed4JModuleSourceId source) {
    return declared.getOrDefault(source, SourceVersions.NONE);
  }

  private static <V> String describe(List<Declared<V>> declarations) {
    return declarations
      .stream()
      .map(declaration -> declaration.version() + " (" + declaration.source() + ")")
      .collect(Collectors.joining(", "));
  }

  private record Declared<V>(Seed4JModuleSource source, V version) {}

  private record NpmVersion(NodePackagesVersionSource source, NodePackage node) {}

  private static final class SourceVersions {

    private static final SourceVersions NONE = new SourceVersions();

    private final Map<String, JavaDependencyVersion> java = new LinkedHashMap<>();
    private final Map<String, NpmVersion> npm = new LinkedHashMap<>();
    private final Map<String, DockerImageVersion> docker = new LinkedHashMap<>();

    private void read(Seed4JModuleSource source, Seed4JDependenciesVersions files) {
      files.maven().ifPresent(path -> putJava(VersionsFiles.maven(content(source, path))));
      files.gradleVersionCatalog().ifPresent(path -> putJava(VersionsFiles.gradleVersionCatalog(content(source, path))));
      files.npm().forEach((npmSource, path) -> putNpm(npmSource, VersionsFiles.npm(content(source, path))));
      files
        .docker()
        .ifPresent(path ->
          VersionsFiles.docker(content(source, path)).forEach(version -> docker.putIfAbsent(version.name().get(), version))
        );
    }

    private void putJava(List<JavaDependencyVersion> versions) {
      versions.forEach(version -> java.putIfAbsent(version.slug().slug(), version));
    }

    private void putNpm(NodePackagesVersionSource npmSource, Collection<NodePackage> packages) {
      packages.forEach(node -> npm.putIfAbsent(npmSource.name() + "/" + node.name().get(), new NpmVersion(npmSource, node)));
    }

    private static String content(Seed4JModuleSource source, String path) {
      return source
        .read(path)
        .map(bytes -> new String(bytes, UTF_8))
        .orElseThrow(() -> GeneratorException.technicalError("Can't find dependencies versions file " + path + " declared by " + source));
    }

    private Map<String, JavaDependencyVersion> java() {
      return java;
    }

    private Map<String, NpmVersion> npm() {
      return npm;
    }

    private Map<String, DockerImageVersion> docker() {
      return docker;
    }
  }
}
