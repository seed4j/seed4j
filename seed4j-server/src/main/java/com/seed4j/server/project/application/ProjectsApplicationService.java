package com.seed4j.server.project.application;

import com.seed4j.server.project.domain.ProjectPath;
import com.seed4j.server.project.domain.ProjectsRepository;
import com.seed4j.server.project.domain.download.Project;
import com.seed4j.server.project.domain.download.ProjectsDownloader;
import com.seed4j.server.project.domain.history.ProjectHistories;
import com.seed4j.server.project.domain.history.ProjectHistory;
import com.seed4j.server.shared.projectfolder.domain.ProjectFolder;
import org.springframework.stereotype.Service;

@Service
public class ProjectsApplicationService {

  private final ProjectHistories histories;
  private final ProjectsDownloader downloader;

  public ProjectsApplicationService(ProjectFolder projectFolder, ProjectsRepository projects, ProjectHistories histories) {
    this.histories = histories;
    downloader = new ProjectsDownloader(projectFolder, projects);
  }

  public Project get(ProjectPath path) {
    return downloader.download(path);
  }

  public ProjectHistory getHistory(ProjectPath path) {
    return histories.get(path);
  }
}
