package com.seed4j.server.project.infrastructure.secondary;

import com.seed4j.api.error.Assert;
import com.seed4j.engine.Seed4JEngine;
import com.seed4j.engine.history.ProjectHistorySummary;
import com.seed4j.server.project.domain.ModuleSlug;
import com.seed4j.server.project.domain.ProjectPath;
import com.seed4j.server.project.domain.history.ModuleParameters;
import com.seed4j.server.project.domain.history.ProjectHistories;
import com.seed4j.server.project.domain.history.ProjectHistory;
import org.springframework.stereotype.Repository;

@Repository
class EngineProjectHistories implements ProjectHistories {

  private final Seed4JEngine engine;

  public EngineProjectHistories(Seed4JEngine engine) {
    this.engine = engine;
  }

  @Override
  public ProjectHistory get(ProjectPath path) {
    Assert.notNull("path", path);

    ProjectHistorySummary summary = engine.history(path.get());

    return new ProjectHistory(summary.modules().stream().map(ModuleSlug::new).toList(), new ModuleParameters(summary.properties()));
  }
}
