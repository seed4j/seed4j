package com.seed4j.engine.apply;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.resource.Seed4JModuleRank;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.api.resource.Seed4JModuleSlugFactory;
import com.seed4j.api.resource.Seed4JModuleTags;
import com.seed4j.engine.Seed4JModuleApplied;
import com.seed4j.engine.Seed4JModuleToApply;
import com.seed4j.engine.catalog.Seed4JHiddenModules;
import com.seed4j.engine.catalog.Seed4JModulesResources;
import com.seed4j.engine.git.JGitGitRepository;
import com.seed4j.engine.javabuild.FileSystemJavaBuildCommandsHandler;
import com.seed4j.engine.javabuild.FileSystemProjectJavaBuildToolRepository;
import com.seed4j.engine.javabuild.JavaDependenciesFixture;
import com.seed4j.engine.nodejs.FileSystemPackageJsonHandler;
import com.seed4j.engine.source.Seed4JModuleSourceId;
import com.seed4j.engine.source.Seed4JModuleSources;
import com.seed4j.engine.source.Seed4JSourcesVersions;
import com.seed4j.engine.source.SourcesJavaDependenciesVersionsRepository;
import java.util.List;
import java.util.Map;

public final class TestSeed4JModules {

  private static final Seed4JModuleSlug SLUG = new Seed4JModuleSlug("test-module");
  private static final Seed4JModuleSources CLASSPATH_SOURCES = Seed4JModuleSources.load(TestSeed4JModules.class.getClassLoader());
  private static final Seed4JSourcesVersions CLASSPATH_VERSIONS = new Seed4JSourcesVersions(CLASSPATH_SOURCES);

  private TestSeed4JModules() {}

  static void apply(Seed4JModule module) {
    apply(module, CLASSPATH_SOURCES, CLASSPATH_VERSIONS, CLASSPATH_SOURCES.first());
  }

  static Seed4JModuleApplied apply(Seed4JModule module, Seed4JModuleSources sources, Seed4JModuleSourceId source) {
    return apply(module, sources, new Seed4JSourcesVersions(sources), source);
  }

  private static Seed4JModuleApplied apply(
    Seed4JModule module,
    Seed4JModuleSources sources,
    Seed4JSourcesVersions versions,
    Seed4JModuleSourceId source
  ) {
    return applyer(module, sources, versions, source).apply(new Seed4JModuleToApply(SLUG, module.properties()));
  }

  private static Seed4JModulesApplyer applyer(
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

    return new Seed4JModulesApplyer(
      modulesRepository,
      new SourcesJavaDependenciesVersionsRepository(versions),
      JavaDependenciesFixture.projectVersionsRepository(),
      new FileSystemProjectJavaBuildToolRepository(),
      new JGitGitRepository(),
      new FileSystemGeneratedProjectRepository()
    );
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
