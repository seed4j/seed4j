package com.seed4j.server.shared.projectfolder.infrastructure.primary;

import com.seed4j.server.shared.projectfolder.domain.ForcedProjectFolder;
import com.seed4j.server.shared.projectfolder.domain.FreeProjectFolder;
import com.seed4j.server.shared.projectfolder.domain.ProjectFolder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
class ProjectFolderConfiguration {

  @Bean
  @Primary
  @ConditionalOnProperty(value = "seed4j.forced-project-folder")
  ProjectFolder forcedProjectFolder(@Value("${seed4j.forced-project-folder}") String forcedProjectFolder) {
    return new ForcedProjectFolder(forcedProjectFolder);
  }

  @Bean
  @ConditionalOnMissingBean
  ProjectFolder freeProjectFolder() {
    return new FreeProjectFolder();
  }
}
