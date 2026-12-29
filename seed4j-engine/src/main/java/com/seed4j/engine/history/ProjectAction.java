package com.seed4j.engine.history;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.Assert;
import java.time.Instant;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public final class ProjectAction {

  private final Seed4JModuleSlug module;
  private final Instant date;
  private final ModuleParameters parameters;

  private ProjectAction(ProjectActionBuilder builder) {
    Assert.notNull("module", builder.module);
    Assert.notNull("date", builder.date);
    Assert.notNull("parameters", builder.parameters);

    module = builder.module;
    date = builder.date;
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

  public ModuleParameters parameters() {
    return parameters;
  }

  private static final class ProjectActionBuilder
    implements ProjectActionModuleBuilder, ProjectActionDateBuilder, ProjectActionParametersBuilder
  {

    private @Nullable Seed4JModuleSlug module;
    private @Nullable Instant date;
    private @Nullable ModuleParameters parameters;

    @Override
    public ProjectActionDateBuilder module(Seed4JModuleSlug module) {
      this.module = module;

      return this;
    }

    @Override
    public ProjectActionParametersBuilder date(Instant date) {
      this.date = date;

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
    ProjectActionParametersBuilder date(Instant date);
  }

  public interface ProjectActionParametersBuilder {
    ProjectAction parameters(ModuleParameters properties);

    default ProjectAction parameters(Map<String, Object> properties) {
      return parameters(new ModuleParameters(properties));
    }
  }
}
