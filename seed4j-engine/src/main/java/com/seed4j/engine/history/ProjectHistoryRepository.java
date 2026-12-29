package com.seed4j.engine.history;

import com.seed4j.api.properties.Seed4JProjectFolder;

public interface ProjectHistoryRepository {
  void save(Seed4JProjectFolder path, ProjectAction action);

  ProjectHistory get(Seed4JProjectFolder path);
}
