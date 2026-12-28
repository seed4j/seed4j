package com.seed4j.module.infrastructure.secondary;

import com.seed4j.api.error.Assert;
import com.seed4j.api.javaproperties.ApplicationPropertyComment;
import com.seed4j.api.javaproperties.ApplicationPropertyComments;
import com.seed4j.api.properties.Seed4JProjectFolder;
import java.util.function.Consumer;

class FileSystemApplicationPropertyCommentsCommandsHandler {

  public void handle(Seed4JProjectFolder projectFolder, ApplicationPropertyComments comments) {
    Assert.notNull("projectFolder", projectFolder);
    Assert.notNull("comments", comments);

    comments.get().forEach(setComment(projectFolder));
  }

  private Consumer<ApplicationPropertyComment> setComment(Seed4JProjectFolder projectFolder) {
    return comment ->
      ApplicationPropertiesFilePaths.existing(projectFolder, comment.file(), ".properties").ifPresent(path ->
        new PropertiesFileApplicationPropertyCommentsHandler(path).set(comment.key(), comment.value())
      );
  }
}
