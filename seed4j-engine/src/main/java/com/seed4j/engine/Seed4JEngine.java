package com.seed4j.engine;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.properties.Seed4JProjectFolder;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.engine.Seed4JDeclaredSource.LocalSource;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.apply.FileSystemGeneratedProjectRepository;
import com.seed4j.engine.apply.FileSystemGitIgnoreHandler;
import com.seed4j.engine.apply.FileSystemProjectFiles;
import com.seed4j.engine.apply.FileSystemReplacer;
import com.seed4j.engine.apply.FileSystemSeed4JModuleFiles;
import com.seed4j.engine.apply.FileSystemSeed4JModulesRepository;
import com.seed4j.engine.apply.FileSystemStartupCommandsReadmeCommandsHandler;
import com.seed4j.engine.apply.MustacheTemplateRenderer;
import com.seed4j.engine.apply.Seed4JModulesApplyer;
import com.seed4j.engine.catalog.Seed4JHiddenModules;
import com.seed4j.engine.catalog.Seed4JModulesGraph;
import com.seed4j.engine.catalog.Seed4JModulesResources;
import com.seed4j.engine.git.JGitGitRepository;
import com.seed4j.engine.history.FileSystemProjectHistoryRepository;
import com.seed4j.engine.history.ProjectHistories;
import com.seed4j.engine.history.ProjectHistorySummary;
import com.seed4j.engine.javabuild.FileSystemJavaBuildCommandsHandler;
import com.seed4j.engine.javabuild.FileSystemProjectJavaBuildToolRepository;
import com.seed4j.engine.javabuild.Seed4JJavaDependenciesRepository;
import com.seed4j.engine.javabuild.maven.MavenProjectJavaDependenciesRepository;
import com.seed4j.engine.nodejs.FileSystemPackageJsonHandler;
import com.seed4j.engine.nodejs.LazyNodePackagesInstaller;
import com.seed4j.engine.preset.FileSystemSeed4JPresetRepository;
import com.seed4j.engine.preset.Presets;
import com.seed4j.engine.preset.Seed4JPresetRepository;
import com.seed4j.engine.shared.EngineJson;
import com.seed4j.engine.source.LocatedSource;
import com.seed4j.engine.source.Seed4JModuleSources;
import com.seed4j.engine.source.Seed4JSourcesVersions;
import com.seed4j.engine.source.SourcesJavaDependenciesVersionsRepository;
import com.seed4j.engine.sourcesresolution.ResolvedSource;
import com.seed4j.engine.sourcesresolution.Seed4JApiVersion;
import com.seed4j.engine.sourcesresolution.SourcesResolvers;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.ObjectMapper;

/**
 * The Seed4J engine: lists the modules of the module sources (seed4j-core-modules, extensions), applies them to projects
 * and reads the history of the applied modules. The module sources are the ones found on the classpath, or the ones given
 * to {@link Seed4JEngineBuilder#sources(List)}.
 *
 * <p>
 * {@link #create()} gives an engine ready to use; {@link #builder()} replaces some of its parts. The module sources are
 * read when the engine is built: build it once and share it, an engine can be used by several threads at the same time.
 * Close it when it is not used anymore, to release the files of the given module sources.
 * </p>
 */
public final class Seed4JEngine implements AutoCloseable {

  private final Seed4JModuleEvents events;
  private final FileSystemSeed4JModulesRepository modules;
  private final Seed4JModulesApplyer applyer;
  private final Seed4JPresetRepository presets;
  private final ProjectHistories histories;
  private final Seed4JModuleSources sources;

  private Seed4JEngine(Seed4JEngineBuilder builder) {
    ObjectMapper json = EngineJson.mapper();
    FileSystemProjectFiles projectFiles = new FileSystemProjectFiles();
    EngineSources engineSources = EngineSources.of(builder.sources, builder.sourcesResolution);
    FileSystemProjectJavaBuildToolRepository javaBuildTools = new FileSystemProjectJavaBuildToolRepository();

    sources = engineSources.sources();
    events = builder.events;
    histories = new ProjectHistories(new FileSystemProjectHistoryRepository(json));
    try {
      modules = modules(engineSources, projectFiles, javaBuildTools, resources(engineSources, builder));
    } catch (RuntimeException e) {
      sources.close();
      throw e;
    }
    presets = Optional.ofNullable(builder.presets).orElseGet(() ->
      new FileSystemSeed4JPresetRepository(json, projectFiles, builder.presetFolder)
    );

    applyer = new Seed4JModulesApplyer(
      modules,
      new SourcesJavaDependenciesVersionsRepository(engineSources.versions()),
      new Seed4JJavaDependenciesRepository(List.of(new MavenProjectJavaDependenciesRepository())),
      javaBuildTools,
      new JGitGitRepository(),
      new FileSystemGeneratedProjectRepository()
    );
  }

  /**
   * Releases the jars and folders of the module sources given to {@link Seed4JEngineBuilder#sources(List)}: the engine
   * can't be used afterwards. Nothing to release for the sources of the classpath.
   */
  @Override
  public void close() {
    sources.close();
  }

  private static Seed4JModulesResources resources(EngineSources sources, Seed4JEngineBuilder builder) {
    if (builder.modules == null) {
      return sources.sources().resources(sources.versions(), builder.hiddenModules, new LazyNodePackagesInstaller());
    }

    return new Seed4JModulesResources(Map.of(sources.sources().first(), builder.modules), new Seed4JHiddenModules(List.of(), List.of()));
  }

  private FileSystemSeed4JModulesRepository modules(
    EngineSources sources,
    FileSystemProjectFiles projectFiles,
    FileSystemProjectJavaBuildToolRepository javaBuildTools,
    Seed4JModulesResources resources
  ) {
    MustacheTemplateRenderer templateRenderer = new MustacheTemplateRenderer();
    FileSystemReplacer fileReplacer = new FileSystemReplacer(templateRenderer);
    FileSystemSeed4JModuleFiles files = new FileSystemSeed4JModuleFiles(projectFiles, sources.sources(), templateRenderer);

    return new FileSystemSeed4JModulesRepository(
      histories,
      resources,
      files,
      fileReplacer,
      new FileSystemGitIgnoreHandler(fileReplacer),
      new FileSystemJavaBuildCommandsHandler(javaBuildTools, files, fileReplacer),
      new FileSystemPackageJsonHandler(sources.versions(), templateRenderer),
      new FileSystemStartupCommandsReadmeCommandsHandler(fileReplacer)
    );
  }

  /**
   * The version of the seed4j-api this application runs, e.g. {@code 3.1.0}: it runs the module sources built with a
   * seed4j-api of the same major version and the same or an earlier minor version. Needs no engine.
   */
  public static String apiVersion() {
    return Seed4JApiVersion.hostRelease();
  }

  /**
   * An engine with the module sources found on the classpath, ready to use.
   */
  public static Seed4JEngine create() {
    return builder().build();
  }

  /**
   * Builds an engine replacing some of its parts: each part not given keeps the one of {@link #create()}.
   */
  public static Seed4JEngineBuilder builder() {
    return new Seed4JEngineBuilder();
  }

  /**
   * Applies the given modules in the order of the modules graph (a module after the ones it depends on, without adding
   * them); the events listener receives each applied module.
   */
  public void apply(Seed4JModulesToApply modulesToApply) {
    Collection<Seed4JModuleApplied> modulesApplied = applyer.apply(modulesToApply);

    modulesApplied.forEach(events::dispatch);
  }

  /**
   * Applies the given module only, without the modules it depends on; the events listener receives it.
   */
  public void apply(Seed4JModuleToApply moduleToApply) {
    Seed4JModuleApplied moduleApplied = applyer.apply(moduleToApply);

    events.dispatch(moduleApplied);
  }

  /**
   * The available modules, without the hidden ones.
   */
  public Seed4JModulesResources modules() {
    return modules.resources();
  }

  /**
   * The available modules and features by dependency level: the order in which the modules apply.
   */
  public Seed4JModulesGraph graph() {
    return modules.graph();
  }

  /**
   * The presets (lists of modules to apply together), read at each call.
   */
  public Presets presets() {
    return presets.getPresets();
  }

  /**
   * The modules applied to the given project, and their latest properties.
   */
  public ProjectHistorySummary history(String projectFolder) {
    return histories.summary(new Seed4JProjectFolder(projectFolder));
  }

  /**
   * The module sources (the declared ones, else the ones of the thread class loader) and the versions of their
   * dependencies, read once.
   */
  private record EngineSources(Seed4JModuleSources sources, Seed4JSourcesVersions versions) {
    private static EngineSources of(@Nullable List<Seed4JDeclaredSource> declared, Seed4JSourcesResolution resolution) {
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
              case LocalSource local -> Stream.of(LocatedSource.local(local.location(), local.dependencies()));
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

  public static final class Seed4JEngineBuilder {

    private Seed4JHiddenModules hiddenModules = new Seed4JHiddenModules(List.of(), List.of());
    private Seed4JModuleEvents events = moduleApplied -> {};
    private String presetFolder = "presets";
    private @Nullable Collection<Seed4JModuleResource> modules;
    private @Nullable List<Seed4JDeclaredSource> sources;
    private Seed4JSourcesResolution sourcesResolution = Seed4JSourcesResolution.defaults();
    private @Nullable Seed4JPresetRepository presets;

    private Seed4JEngineBuilder() {}

    /**
     * The modules (and the modules depending on them) not to provide; none by default.
     */
    public Seed4JEngineBuilder hiddenModules(Seed4JHiddenModules hiddenModules) {
      Assert.notNull("hiddenModules", hiddenModules);

      this.hiddenModules = hiddenModules;

      return this;
    }

    /**
     * Receives each applied module; nothing by default.
     */
    public Seed4JEngineBuilder eventsListener(Seed4JModuleEvents events) {
      Assert.notNull("events", events);

      this.events = events;

      return this;
    }

    /**
     * The classpath folder of the presets ({@code *.json} files), {@code presets} by default.
     */
    public Seed4JEngineBuilder presetFolder(String presetFolder) {
      Assert.notBlank("presetFolder", presetFolder);

      this.presetFolder = presetFolder;

      return this;
    }

    /**
     * The module sources, in this order, instead of the sources of the classpath: each one is loaded on its own, with
     * seed4j-api shared with the engine. A module reads its templates and the versions of its dependencies from its own
     * source first, then from the other sources in this order.
     */
    public Seed4JEngineBuilder sources(List<Seed4JDeclaredSource> sources) {
      Assert.notEmpty("sources", sources);

      this.sources = List.copyOf(sources);

      return this;
    }

    /**
     * Where and how the sources declared by Maven coordinate are resolved: {@link Seed4JSourcesResolution#defaults()} by
     * default.
     */
    public Seed4JEngineBuilder sourcesResolution(Seed4JSourcesResolution sourcesResolution) {
      Assert.notNull("sourcesResolution", sourcesResolution);

      this.sourcesResolution = sourcesResolution;

      return this;
    }

    /**
     * The modules to provide and apply, instead of the modules of the sources (the hidden modules are not used). They are
     * read as modules of the first source (the first given to {@link #sources(List)}, else the first classpath source: the
     * project under test): its files and the versions of its dependencies come first, then the ones of the other sources.
     */
    public Seed4JEngineBuilder modules(Collection<Seed4JModuleResource> modules) {
      Assert.notNull("modules", modules);

      this.modules = List.copyOf(modules);
      return this;
    }

    /**
     * The presets, instead of the ones of the preset folder.
     */
    public Seed4JEngineBuilder presets(Seed4JPresetRepository presets) {
      Assert.notNull("presets", presets);

      this.presets = presets;

      return this;
    }

    /**
     * The engine with the given parts, reading the given module sources, or else the ones of the thread class loader.
     *
     * @throws com.seed4j.api.error.Seed4JException when a given source can't be read (path not found, no module nor
     *     dependencies versions) or when the modules can't make a graph (no module, duplicated slug, unknown dependency)
     */
    public Seed4JEngine build() {
      return new Seed4JEngine(this);
    }
  }
}
