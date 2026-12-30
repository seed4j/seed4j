package com.seed4j.engine.history;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.Assert;
import com.seed4j.engine.source.Seed4JModuleSourceId;
import java.time.Instant;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public final class ProjectAction {

  private final Seed4JModuleSlug module;
  private final Instant date;
  private final Seed4JModuleSourceId source;
  private final ModuleParameters parameters;

  private ProjectAction(ProjectActionBuilder builder) {
    Assert.notNull("module", builder.module);
    Assert.notNull("date", builder.date);
    Assert.notNull("source", builder.source);
    Assert.notNull("parameters", builder.parameters);

    module = builder.module;
    date = builder.date;
    source = builder.source;
    parameters = builder.parameters;
  }

  public static ProjectActionModuleBuilder builder() {
    return new ProjectActionBuilder();
  }

  public Seed4JModuleSlug module() {
    return module;
  }

  public Instant date() {
    return date;
  }

  /**
   * The source that provided the module: its coordinate (groupId:artifactId:version) or its path,
   * {@link Seed4JModuleSourceId#UNKNOWN} for an action recorded before the sources were recorded.
   */
  public Seed4JModuleSourceId source() {
    return source;
  }

  public ModuleParameters parameters() {
    return parameters;
  }

  private static final class ProjectActionBuilder
    implements ProjectActionModuleBuilder, ProjectActionDateBuilder, ProjectActionSourceBuilder, ProjectActionParametersBuilder
  {

    private @Nullable Seed4JModuleSlug module;
    private @Nullable Instant date;
    private @Nullable Seed4JModuleSourceId source;
    private @Nullable ModuleParameters parameters;

    @Override
    public ProjectActionDateBuilder module(Seed4JModuleSlug module) {
      this.module = module;

      return this;
    }

    @Override
    public ProjectActionSourceBuilder date(Instant date) {
      this.date = date;

      return this;
    }

    @Override
    public ProjectActionParametersBuilder source(Seed4JModuleSourceId source) {
      this.source = source;

      return this;
    }

    @Override
    public ProjectAction parameters(ModuleParameters properties) {
      this.parameters = properties;

      return new ProjectAction(this);
    }
  }

  public interface ProjectActionModuleBuilder {
    ProjectActionDateBuilder module(Seed4JModuleSlug module);

    default ProjectActionDateBuilder module(String module) {
      return module(new Seed4JModuleSlug(module));
    }
  }

  public interface ProjectActionDateBuilder {
    ProjectActionSourceBuilder date(Instant date);
  }

  public interface ProjectActionSourceBuilder {
    ProjectActionParametersBuilder source(Seed4JModuleSourceId source);
  }

  public interface ProjectActionParametersBuilder {
    ProjectAction parameters(ModuleParameters properties);

    default ProjectAction parameters(Map<String, Object> properties) {
      return parameters(new ModuleParameters(properties));
    }
  }
}
