package com.seed4j.engine;

import com.seed4j.history.application.ProjectHistoryApplicationService;
import com.seed4j.history.infrastructure.primary.JavaProjectHistories;
import com.seed4j.history.infrastructure.primary.ProjectHistorySummary;
import com.seed4j.history.infrastructure.secondary.FileSystemProjectHistoryRepository;
import com.seed4j.module.domain.Seed4JModuleApplied;
import com.seed4j.module.domain.Seed4JModuleEvents;
import com.seed4j.module.domain.Seed4JModuleToApply;
import com.seed4j.module.domain.Seed4JModulesApplyer;
import com.seed4j.module.domain.Seed4JModulesRepository;
import com.seed4j.module.domain.Seed4JModulesToApply;
import com.seed4j.module.domain.Seed4JPresetRepository;
import com.seed4j.module.domain.javadependency.JavaDependenciesVersionsRepository;
import com.seed4j.module.domain.javadependency.ProjectJavaDependenciesRepository;
import com.seed4j.module.domain.landscape.Seed4JLandscape;
import com.seed4j.module.domain.preset.Presets;
import com.seed4j.module.domain.resource.Seed4JHiddenModules;
import com.seed4j.module.domain.resource.Seed4JModulesResources;
import com.seed4j.module.infrastructure.secondary.FileSystemGeneratedProjectRepository;
import com.seed4j.module.infrastructure.secondary.FileSystemGitIgnoreHandler;
import com.seed4j.module.infrastructure.secondary.FileSystemPackageJsonHandler;
import com.seed4j.module.infrastructure.secondary.FileSystemProjectFiles;
import com.seed4j.module.infrastructure.secondary.FileSystemReplacer;
import com.seed4j.module.infrastructure.secondary.FileSystemSeed4JModuleFiles;
import com.seed4j.module.infrastructure.secondary.FileSystemSeed4JModulesRepository;
import com.seed4j.module.infrastructure.secondary.FileSystemSeed4JPresetRepository;
import com.seed4j.module.infrastructure.secondary.FileSystemStartupCommandsReadmeCommandsHandler;
import com.seed4j.module.infrastructure.secondary.file.MustacheTemplateRenderer;
import com.seed4j.module.infrastructure.secondary.git.JGitGitRepository;
import com.seed4j.module.infrastructure.secondary.javabuild.FileSystemProjectJavaBuildToolRepository;
import com.seed4j.module.infrastructure.secondary.javadependency.FileSystemJavaBuildCommandsHandler;
import com.seed4j.module.infrastructure.secondary.javadependency.Seed4JJavaDependenciesRepository;
import com.seed4j.module.infrastructure.secondary.javadependency.maven.MavenProjectJavaDependenciesRepository;
import com.seed4j.module.infrastructure.secondary.nodejs.LazyNodePackagesInstaller;
import com.seed4j.module.infrastructure.secondary.source.Seed4JModuleSources;
import com.seed4j.module.infrastructure.secondary.source.Seed4JSourcesVersions;
import com.seed4j.module.infrastructure.secondary.source.SourcesJavaDependenciesVersionsRepository;
import com.seed4j.shared.error.domain.Assert;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.ObjectMapper;

/**
 * The Seed4J engine: lists the modules of the module sources found on the classpath (seed4j-core-modules, extensions),
 * applies them to projects and reads the history of the applied modules.
 *
 * <p>
 * {@link #create()} gives an engine ready to use; {@link #builder()} replaces some of its parts.
 * </p>
 */
public final class Seed4JEngine {

  private final Seed4JModuleEvents events;
  private final Seed4JModulesRepository modules;
  private final Seed4JModulesApplyer applyer;
  private final Seed4JPresetRepository presets;
  private final JavaProjectHistories histories;

  private Seed4JEngine(Seed4JEngineBuilder builder) {
    ObjectMapper json = EngineJson.mapper();
    FileSystemProjectFiles projectFiles = new FileSystemProjectFiles();
    ClasspathSources sources = new ClasspathSources();
    FileSystemProjectJavaBuildToolRepository javaBuildTools = new FileSystemProjectJavaBuildToolRepository();

    events = builder.events;
    histories = new JavaProjectHistories(new ProjectHistoryApplicationService(new FileSystemProjectHistoryRepository(json)));
    modules = Optional.ofNullable(builder.modules).orElseGet(() ->
      defaultModules(sources, projectFiles, javaBuildTools, builder.hiddenModules)
    );
    presets = Optional.ofNullable(builder.presets).orElseGet(() ->
      new FileSystemSeed4JPresetRepository(json, projectFiles, builder.presetFolder)
    );

    JavaDependenciesVersionsRepository javaVersions = Optional.ofNullable(builder.javaVersions).orElseGet(() ->
      new SourcesJavaDependenciesVersionsRepository(sources.versions())
    );
    ProjectJavaDependenciesRepository projectDependencies = Optional.ofNullable(builder.projectDependencies).orElseGet(() ->
      new Seed4JJavaDependenciesRepository(List.of(new MavenProjectJavaDependenciesRepository()))
    );
    applyer = new Seed4JModulesApplyer(
      modules,
      javaVersions,
      projectDependencies,
      javaBuildTools,
      new JGitGitRepository(),
      new FileSystemGeneratedProjectRepository()
    );
  }

  private FileSystemSeed4JModulesRepository defaultModules(
    ClasspathSources sources,
    FileSystemProjectFiles projectFiles,
    FileSystemProjectJavaBuildToolRepository javaBuildTools,
    Seed4JHiddenModules hiddenModules
  ) {
    MustacheTemplateRenderer templateRenderer = new MustacheTemplateRenderer();
    FileSystemReplacer fileReplacer = new FileSystemReplacer(templateRenderer);
    FileSystemSeed4JModuleFiles files = new FileSystemSeed4JModuleFiles(projectFiles, sources.sources(), templateRenderer);

    return new FileSystemSeed4JModulesRepository(
      histories,
      sources.sources().resources(sources.versions(), hiddenModules, new LazyNodePackagesInstaller()),
      files,
      fileReplacer,
      new FileSystemGitIgnoreHandler(fileReplacer),
      new FileSystemJavaBuildCommandsHandler(javaBuildTools, files, fileReplacer),
      new FileSystemPackageJsonHandler(sources.versions(), templateRenderer),
      new FileSystemStartupCommandsReadmeCommandsHandler(fileReplacer)
    );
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

  public void apply(Seed4JModulesToApply modulesToApply) {
    Collection<Seed4JModuleApplied> modulesApplied = applyer.apply(modulesToApply);

    modulesApplied.forEach(events::dispatch);
  }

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

  public Seed4JLandscape landscape() {
    return modules.landscape();
  }

  public Presets presets() {
    return presets.getPresets();
  }

  /**
   * The modules applied to the given project, and their latest properties.
   */
  public ProjectHistorySummary history(String projectFolder) {
    return histories.get(projectFolder);
  }

  /**
   * The module sources of the thread class loader, read when a part of the engine needs them.
   */
  private static final class ClasspathSources {

    private @Nullable Seed4JModuleSources sources;
    private @Nullable Seed4JSourcesVersions versions;

    private Seed4JModuleSources sources() {
      if (sources == null) {
        sources = Seed4JModuleSources.load(Thread.currentThread().getContextClassLoader());
      }

      return sources;
    }

    private Seed4JSourcesVersions versions() {
      if (versions == null) {
        versions = new Seed4JSourcesVersions(sources());
      }

      return versions;
    }
  }

  public static final class Seed4JEngineBuilder {

    private Seed4JHiddenModules hiddenModules = new Seed4JHiddenModules(List.of(), List.of());
    private Seed4JModuleEvents events = moduleApplied -> {};
    private String presetFolder = "presets";
    private @Nullable Seed4JModulesRepository modules;
    private @Nullable JavaDependenciesVersionsRepository javaVersions;
    private @Nullable ProjectJavaDependenciesRepository projectDependencies;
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
     * The modules to provide and apply, instead of the modules of the classpath sources (the hidden modules are not used).
     */
    public Seed4JEngineBuilder modules(Seed4JModulesRepository modules) {
      Assert.notNull("modules", modules);

      this.modules = modules;

      return this;
    }

    /**
     * The versions of the Java dependencies added by the modules, instead of the versions of the classpath sources.
     */
    public Seed4JEngineBuilder javaVersions(JavaDependenciesVersionsRepository javaVersions) {
      Assert.notNull("javaVersions", javaVersions);

      this.javaVersions = javaVersions;

      return this;
    }

    /**
     * The Java dependencies already in the projects, instead of the ones read from their build files.
     */
    public Seed4JEngineBuilder projectDependencies(ProjectJavaDependenciesRepository projectDependencies) {
      Assert.notNull("projectDependencies", projectDependencies);

      this.projectDependencies = projectDependencies;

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

    public Seed4JEngine build() {
      return new Seed4JEngine(this);
    }
  }
}
