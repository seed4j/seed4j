package com.seed4j.module.infrastructure.secondary;

import com.seed4j.api.Indentation;
import com.seed4j.api.error.Assert;
import com.seed4j.api.javaproperties.ApplicationPropertyComment;
import com.seed4j.api.javaproperties.ApplicationPropertyComments;
import com.seed4j.api.properties.Seed4JProjectFolder;
import java.util.function.Consumer;

class FileSystemYamlApplicationPropertyCommentsCommandsHandler {

  public void handle(Indentation indentation, Seed4JProjectFolder projectFolder, ApplicationPropertyComments comments) {
    Assert.notNull("projectFolder", projectFolder);
    Assert.notNull("comments", comments);

    comments.get().forEach(setComment(indentation, projectFolder));
  }

  private Consumer<ApplicationPropertyComment> setComment(Indentation indentation, Seed4JProjectFolder projectFolder) {
    return comment ->
      ApplicationPropertiesFilePaths.existing(projectFolder, comment.file(), ".yml").ifPresent(path ->
        new YamlFileApplicationPropertiesHandler(path, indentation).setComment(comment.key(), comment.value())
      );
  }
}
