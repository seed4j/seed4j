package com.seed4j.server.shared.projectfolder.domain;

public interface ProjectFolder {
  boolean isInvalid(String folderPath);

  String generatePath();
}
