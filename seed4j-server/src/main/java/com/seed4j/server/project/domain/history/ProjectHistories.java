package com.seed4j.server.project.domain.history;

import com.seed4j.server.project.domain.ProjectPath;

public interface ProjectHistories {
  ProjectHistory get(ProjectPath path);
}
