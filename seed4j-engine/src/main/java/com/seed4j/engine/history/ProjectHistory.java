package com.seed4j.engine.history;

import com.seed4j.engine.shared.Seed4JCollections;
import java.util.Collection;

public class ProjectHistory {

  private final Collection<ProjectAction> actions;

  public ProjectHistory(Collection<ProjectAction> actions) {
    this.actions = Seed4JCollections.immutable(actions);
  }

  public Collection<ProjectAction> actions() {
    return actions;
  }

  public ModuleParameters latestProperties() {
    return actions.stream().map(ProjectAction::parameters).reduce(ModuleParameters.EMPTY, ModuleParameters::merge);
  }
}
