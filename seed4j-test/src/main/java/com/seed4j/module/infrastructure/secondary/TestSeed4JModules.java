package com.seed4j.module.infrastructure.secondary;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.resource.Seed4JModuleRank;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.api.resource.Seed4JModuleSlugFactory;
import com.seed4j.api.resource.Seed4JModuleTags;
import com.seed4j.engine.Seed4JEngine;
import com.seed4j.engine.Seed4JModuleToApply;
import com.seed4j.engine.apply.FileSystemGitIgnoreHandler;
import com.seed4j.engine.apply.FileSystemProjectFiles;
import com.seed4j.engine.apply.FileSystemReplacer;
import com.seed4j.engine.apply.FileSystemSeed4JModuleFiles;
import com.seed4j.engine.apply.FileSystemSeed4JModulesRepository;
import com.seed4j.engine.apply.FileSystemStartupCommandsReadmeCommandsHandler;
import com.seed4j.engine.apply.MustacheTemplateRenderer;
import com.seed4j.engine.catalog.Seed4JHiddenModules;
import com.seed4j.engine.catalog.Seed4JModulesResources;
import com.seed4j.engine.javabuild.FileSystemJavaBuildCommandsHandler;
import com.seed4j.engine.javabuild.FileSystemProjectJavaBuildToolRepository;
import com.seed4j.engine.nodejs.FileSystemPackageJsonHandler;
import com.seed4j.engine.preset.Presets;
import com.seed4j.engine.source.Seed4JModuleSourceId;
import com.seed4j.engine.source.Seed4JModuleSources;
import com.seed4j.engine.source.Seed4JSourcesVersions;
import com.seed4j.engine.source.SourcesJavaDependenciesVersionsRepository;
import com.seed4j.module.infrastructure.secondary.javadependency.JavaDependenciesFixture;
import java.util.List;
import java.util.Map;

/**
 * Applies a module in tests with the module sources of the test classpath: the project under test (the folders of the
 * classpath, its classes come first), seed4j-core-modules and the other extensions it depends on, with their
 * dependencies versions files.
 */
public final class TestSeed4JModules {

  private static final Seed4JModuleSlug SLUG = new Seed4JModuleSlug("test-module");
  private static final Seed4JModuleSources CLASSPATH_SOURCES = Seed4JModuleSources.load(TestSeed4JModules.class.getClassLoader());
  private static final Seed4JSourcesVersions CLASSPATH_VERSIONS = new Seed4JSourcesVersions(CLASSPATH_SOURCES);

  private TestSeed4JModules() {}

  static void apply(Seed4JModule module) {
    apply(module, CLASSPATH_SOURCES, CLASSPATH_VERSIONS, CLASSPATH_SOURCES.first());
  }

  private static void apply(Seed4JModule module, Seed4JModuleSources sources, Seed4JSourcesVersions versions, Seed4JModuleSourceId source) {
    engine(module, sources, versions, source).apply(new Seed4JModuleToApply(SLUG, module.properties()));
  }

  private static Seed4JEngine engine(
    Seed4JModule module,
    Seed4JModuleSources sources,
    Seed4JSourcesVersions versions,
    Seed4JModuleSourceId source
  ) {
    MustacheTemplateRenderer templateRenderer = new MustacheTemplateRenderer();
    FileSystemReplacer fileReplacer = new FileSystemReplacer(templateRenderer);
    FileSystemSeed4JModuleFiles files = new FileSystemSeed4JModuleFiles(new FileSystemProjectFiles(), sources, templateRenderer);

    FileSystemSeed4JModulesRepository modulesRepository = new FileSystemSeed4JModulesRepository(
      moduleApplied -> {},
      new Seed4JModulesResources(Map.of(source, List.of(resource(module))), new Seed4JHiddenModules(List.of(), List.of())),
      files,
      fileReplacer,
      new FileSystemGitIgnoreHandler(fileReplacer),
      new FileSystemJavaBuildCommandsHandler(new FileSystemProjectJavaBuildToolRepository(), files, fileReplacer),
      new FileSystemPackageJsonHandler(versions, templateRenderer),
      new FileSystemStartupCommandsReadmeCommandsHandler(fileReplacer)
    );

    return Seed4JEngine.builder()
      .modules(modulesRepository)
      .javaVersions(new SourcesJavaDependenciesVersionsRepository(versions))
      .projectDependencies(JavaDependenciesFixture.projectVersionsRepository())
      .presets(() -> new Presets(List.of()))
      .build();
  }

  private static Seed4JModuleResource resource(Seed4JModule module) {
    return Seed4JModuleResource.builder()
      .slug(new TestModuleSlug())
      .withoutProperties()
      .apiDoc("test", "Test module")
      .standalone()
      .tags(Seed4JModuleTags.builder().build())
      .factory(properties -> module);
  }

  private static final class TestModuleSlug implements Seed4JModuleSlugFactory {

    @Override
    public String get() {
      return SLUG.get();
    }

    @Override
    public Seed4JModuleRank rank() {
      return Seed4JModuleRank.RANK_D;
    }
  }
}
