package com.seed4j.engine.source;

import com.seed4j.api.ProjectFiles;
import com.seed4j.api.error.Assert;
import com.seed4j.api.error.Seed4JException;
import com.seed4j.api.nodejs.NodeLazyPackagesInstaller;
import com.seed4j.api.resource.Seed4JDependenciesVersionsProvider;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.seed4j.engine.catalog.Seed4JHiddenModules;
import com.seed4j.engine.catalog.Seed4JModulesResources;
import com.seed4j.engine.shared.ExcludeFromGeneratedCodeCoverage;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.stream.Stream;

/**
 * The module sources, in discovery order, with the providers each one declares.
 */
public final class Seed4JModuleSources implements AutoCloseable {

  private final List<SourceContent> sources;
  private final List<SourceClassLoader> loaders;

  private Seed4JModuleSources(List<SourceContent> sources) {
    this(sources, List.of());
  }

  private Seed4JModuleSources(List<SourceContent> sources, List<SourceClassLoader> loaders) {
    this.sources = List.copyOf(sources);
    this.loaders = List.copyOf(loaders);
  }

  public static Seed4JModuleSources load(ClassLoader loader) {
    Assert.notNull("loader", loader);

    Map<Seed4JModuleSourceId, SourceContentBuilder> builders = new LinkedHashMap<>();
    ServiceLoader.load(Seed4JModuleResourceProvider.class, loader)
      .stream()
      .forEach(provider -> builderFor(builders, provider.type()).modules.add(provider.get()));
    ServiceLoader.load(Seed4JDependenciesVersionsProvider.class, loader)
      .stream()
      .forEach(provider -> builderFor(builders, provider.type()).versions.add(provider.get()));

    return new Seed4JModuleSources(builders.values().stream().map(SourceContentBuilder::build).toList());
  }

  private static SourceContentBuilder builderFor(Map<Seed4JModuleSourceId, SourceContentBuilder> builders, Class<?> providerType) {
    Seed4JModuleSource source = Seed4JModuleSource.of(providerType);

    return builders.computeIfAbsent(source.id(), id -> new SourceContentBuilder(source));
  }

  /**
   * The declared sources, in declaration order, each loaded in its own class loader: a source provides only the modules
   * and dependencies versions whose providers come from its own jar or folder.
   */
  public static Seed4JModuleSources loaded(List<LocatedSource> sources, ClassLoader host) {
    Assert.notNull("sources", sources);
    Assert.notNull("host", host);

    Set<Path> locations = new HashSet<>();
    List<SourceContent> contents = new ArrayList<>();
    List<SourceClassLoader> loaders = new ArrayList<>();
    try {
      for (LocatedSource source : sources) {
        assertExists(source.location());
        Path location = realPath(source.location());
        String name = sourceName(source, location);
        if (!locations.add(location)) {
          throw new DuplicatedSourceException(name);
        }

        contents.add(loaded(source, name, location, host, loaders));
      }
    } catch (RuntimeException e) {
      close(loaders);
      throw e;
    }

    return new Seed4JModuleSources(contents, loaders);
  }

  private static SourceContent loaded(
    LocatedSource declared,
    String name,
    Path location,
    ClassLoader host,
    List<SourceClassLoader> loaders
  ) {
    declared.dependencies().forEach(Seed4JModuleSources::assertExists);

    List<Path> paths = Stream.concat(Stream.of(location), declared.dependencies().stream()).toList();
    SourceClassLoader loader = new SourceClassLoader(name, paths, host);
    loaders.add(loader);
    List<Seed4JModuleResourceProvider> modules = ownProviders(Seed4JModuleResourceProvider.class, loader, name, location);
    List<Seed4JDependenciesVersionsProvider> versions = ownProviders(Seed4JDependenciesVersionsProvider.class, loader, name, location);

    if (modules.isEmpty() && versions.isEmpty()) {
      throw new EmptySourceException(name);
    }

    List<URL> dependencies = declared.dependencies().stream().map(Seed4JModuleSources::url).toList();
    return new SourceContent(Seed4JModuleSource.rooted(url(location), name, dependencies), modules, versions);
  }

  private static String sourceName(LocatedSource source, Path location) {
    String name = source.name();
    if (name == null) {
      return location.toString();
    }

    return name;
  }

  private static void assertExists(Path path) {
    if (Files.notExists(path)) {
      throw new UnknownSourcePathException(path);
    }
  }

  // the providers of the host and of other loaders are rejected before reading their location, which may not be a file
  private static <T> List<T> ownProviders(Class<T> service, SourceClassLoader loader, String name, Path location) {
    try {
      return ServiceLoader.load(service, loader)
        .stream()
        .filter(provider -> provider.type().getClassLoader() == loader && location.equals(codeLocation(provider.type())))
        .map(ServiceLoader.Provider::get)
        .toList();
    } catch (ServiceConfigurationError e) {
      throw new UnreadableSourceException(name, e);
    }
  }

  // compared as real paths: the URL of a code source and the declared path may encode spaces or accents differently
  private static Path codeLocation(Class<?> type) {
    return realPath(toPath(type.getProtectionDomain().getCodeSource().getLocation()));
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "A code source location is always a valid URI")
  private static Path toPath(URL location) {
    try {
      return Path.of(location.toURI());
    } catch (URISyntaxException e) {
      throw Seed4JException.technicalError("Can't read the code source " + location + ": " + e.getMessage(), e);
    }
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "The path exists, the error handling is an hard to test implementation detail")
  private static Path realPath(Path path) {
    try {
      return path.toRealPath();
    } catch (IOException e) {
      throw Seed4JException.technicalError("Can't read the source path " + path + ": " + e.getMessage(), e);
    }
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "A path always has a file URL")
  private static URL url(Path path) {
    try {
      return path.toUri().toURL();
    } catch (MalformedURLException e) {
      throw Seed4JException.technicalError("Can't read the source path " + path + ": " + e.getMessage(), e);
    }
  }

  /**
   * Releases the jars and folders of the loaded sources: their classes can't be loaded anymore.
   */
  @Override
  public void close() {
    close(loaders);
  }

  private static void close(List<SourceClassLoader> loaders) {
    loaders.forEach(Seed4JModuleSources::close);
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "Closing a class loader only fails on an I/O error of the system")
  private static void close(SourceClassLoader loader) {
    try {
      loader.close();
    } catch (IOException e) {
      throw Seed4JException.technicalError("Can't close module source " + loader.getName() + ": " + e.getMessage(), e);
    }
  }

  public static Seed4JModuleSources of(List<SourceContent> sources) {
    Assert.notNull("sources", sources);

    return new Seed4JModuleSources(sources);
  }

  public List<SourceContent> all() {
    return sources;
  }

  /**
   * The first discovered source: on a test classpath, the folders of the project under test, whose classes come first.
   */
  public Seed4JModuleSourceId first() {
    return sources
      .stream()
      .findFirst()
      .map(content -> content.source().id())
      .orElse(Seed4JModuleSourceId.UNKNOWN);
  }

  /**
   * The sources to read for a module: its own source first, then the others in discovery order.
   */
  public List<Seed4JModuleSource> prioritized(Seed4JModuleSourceId own) {
    Assert.notNull("own", own);

    Stream<Seed4JModuleSource> ownSource = sources
      .stream()
      .map(SourceContent::source)
      .filter(source -> source.id().equals(own));
    Stream<Seed4JModuleSource> others = sources
      .stream()
      .map(SourceContent::source)
      .filter(source -> !source.id().equals(own));

    return Stream.concat(ownSource, others).toList();
  }

  /**
   * The files of a module: read from its source first, then from the other sources, then from the host classpath (the
   * templates of seed4j-api and seed4j-engine).
   */
  public ProjectFiles files(Seed4JModuleSourceId own, ProjectFiles host) {
    Assert.notNull("host", host);

    return new SourcedProjectFiles(own, prioritized(own), host);
  }

  /**
   * The modules of the sources, each built with the services of its source.
   */
  public Seed4JModulesResources resources(
    Seed4JSourcesVersions versions,
    Seed4JHiddenModules hiddenModules,
    NodeLazyPackagesInstaller installer
  ) {
    Assert.notNull("versions", versions);
    Assert.notNull("hiddenModules", hiddenModules);
    Assert.notNull("installer", installer);

    Map<Seed4JModuleSourceId, List<Seed4JModuleResource>> resourcesBySource = new LinkedHashMap<>();
    sources.forEach(content -> resourcesBySource.put(content.source().id(), content.resources(versions, installer)));

    return new Seed4JModulesResources(resourcesBySource, hiddenModules);
  }

  public record SourceContent(
    Seed4JModuleSource source,
    List<Seed4JModuleResourceProvider> modules,
    List<Seed4JDependenciesVersionsProvider> versions
  ) {
    public SourceContent {
      Assert.notNull("source", source);
      modules = List.copyOf(modules);
      versions = List.copyOf(versions);
    }

    private List<Seed4JModuleResource> resources(Seed4JSourcesVersions sourcesVersions, NodeLazyPackagesInstaller installer) {
      Seed4JModuleSourceId id = source.id();
      SourceSeed4JModuleServices services = new SourceSeed4JModuleServices(sourcesVersions.docker(id), sourcesVersions.node(id), installer);

      return modules
        .stream()
        .map(provider -> provider.get(services))
        .toList();
    }
  }

  private static final class SourceContentBuilder {

    private final Seed4JModuleSource source;
    private final List<Seed4JModuleResourceProvider> modules = new ArrayList<>();
    private final List<Seed4JDependenciesVersionsProvider> versions = new ArrayList<>();

    private SourceContentBuilder(Seed4JModuleSource source) {
      this.source = source;
    }

    private SourceContent build() {
      return new SourceContent(source, modules, versions);
    }
  }
}
