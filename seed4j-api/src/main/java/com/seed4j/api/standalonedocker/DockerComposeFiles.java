package com.seed4j.api.standalonedocker;

import com.seed4j.api.error.Assert;
import com.seed4j.api.startupcommand.DockerComposeFile;
import java.util.Collection;

public record DockerComposeFiles(Collection<DockerComposeFile> files) {
  public DockerComposeFiles {
    Assert.field("files", files).notNull().noNullElement();
  }

  public Collection<DockerComposeFile> get() {
    return files();
  }
}
