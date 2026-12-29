package com.seed4j.module.infrastructure.secondary;

import com.seed4j.api.error.Assert;
import com.seed4j.api.javaproperties.ApplicationProperties;
import com.seed4j.api.javaproperties.ApplicationProperty;
import com.seed4j.api.properties.Seed4JProjectFolder;
import java.util.function.Consumer;

class FileSystemApplicationPropertiesCommandsHandler {

  public void handle(Seed4JProjectFolder projectFolder, ApplicationProperties properties) {
    Assert.notNull("projectFolder", projectFolder);
    Assert.notNull("properties", properties);

    properties.get().forEach(setProperty(projectFolder));
  }

  private Consumer<ApplicationProperty> setProperty(Seed4JProjectFolder projectFolder) {
    return property ->
      new PropertiesFileApplicationPropertiesHandler(
        ApplicationPropertiesFilePaths.existingOrDefault(projectFolder, property.file(), ".properties")
      ).set(property.key(), property.value());
  }
}
