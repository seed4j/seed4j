package com.seed4j.engine.history;

import com.seed4j.api.error.Assert;
import com.seed4j.api.properties.Seed4JProjectFolder;
import com.seed4j.engine.Seed4JModuleApplied;

/**
 * The history of the modules applied to the projects: each applied module is appended to the history of its project.
 */
public class ProjectHistories implements AppliedModulesHistory {

  private final ProjectHistoryRepository histories;

  public ProjectHistories(ProjectHistoryRepository histories) {
    Assert.notNull("histories", histories);

    this.histories = histories;
  }

  @Override
  public void append(Seed4JModuleApplied moduleApplied) {
    Assert.notNull("moduleApplied", moduleApplied);

    histories.save(moduleApplied.properties().projectFolder(), action(moduleApplied));
  }

  private static ProjectAction action(Seed4JModuleApplied moduleApplied) {
    return ProjectAction.builder()
      .module(moduleApplied.slug())
      .date(moduleApplied.time())
      .source(moduleApplied.source())
      .parameters(moduleApplied.properties().getParameters());
  }

  public ProjectHistorySummary summary(Seed4JProjectFolder folder) {
    ProjectHistory history = histories.get(folder);

    return new ProjectHistorySummary(
      history
        .actions()
        .stream()
        .map(action -> action.module().get())
        .toList(),
      history.latestProperties().get()
    );
  }
}
