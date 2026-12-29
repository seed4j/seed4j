package com.seed4j.history.domain;

import com.seed4j.api.error.Assert;
import com.seed4j.api.properties.Seed4JProjectFolder;
import com.seed4j.shared.collection.domain.Seed4JCollections;
import java.util.Collection;

public class ProjectHistory {

  private final Seed4JProjectFolder path;
  private final Collection<ProjectAction> actions;

  public ProjectHistory(Seed4JProjectFolder path, Collection<ProjectAction> actions) {
    Assert.notNull("path", path);

    this.path = path;
    this.actions = Seed4JCollections.immutable(actions);
  }

  public Seed4JProjectFolder path() {
    return path;
  }

  public Collection<ProjectAction> actions() {
    return actions;
  }

  public ModuleParameters latestProperties() {
    return actions.stream().map(ProjectAction::parameters).reduce(ModuleParameters.EMPTY, ModuleParameters::merge);
  }
}
