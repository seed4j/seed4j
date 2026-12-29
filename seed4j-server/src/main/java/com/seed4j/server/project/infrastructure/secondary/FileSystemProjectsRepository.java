package com.seed4j.server.project.infrastructure.secondary;

import com.seed4j.api.error.Assert;
import com.seed4j.server.project.domain.ProjectPath;
import com.seed4j.server.project.domain.ProjectsRepository;
import com.seed4j.server.project.domain.download.Project;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
class FileSystemProjectsRepository implements ProjectsRepository {

  private final FileSystemProjectDownloader downloader = new FileSystemProjectDownloader();

  @Override
  public Optional<Project> get(ProjectPath path) {
    Assert.notNull("path", path);

    return downloader.download(path);
  }
}
