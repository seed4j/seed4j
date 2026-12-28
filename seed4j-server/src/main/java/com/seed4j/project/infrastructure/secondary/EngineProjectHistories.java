package com.seed4j.project.infrastructure.secondary;

import com.seed4j.engine.Seed4JEngine;
import com.seed4j.history.infrastructure.primary.ProjectHistorySummary;
import com.seed4j.project.domain.ModuleSlug;
import com.seed4j.project.domain.ProjectPath;
import com.seed4j.project.domain.history.ModuleParameters;
import com.seed4j.project.domain.history.ProjectHistories;
import com.seed4j.project.domain.history.ProjectHistory;
import com.seed4j.shared.error.domain.Assert;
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
