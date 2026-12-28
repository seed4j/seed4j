package com.seed4j.api;

import com.seed4j.api.properties.Seed4JProjectFolder;

public interface GeneratedProjectRepository {
  Seed4JProjectFilesPaths list(Seed4JProjectFolder folder, Seed4JFileMatcher files);
}
