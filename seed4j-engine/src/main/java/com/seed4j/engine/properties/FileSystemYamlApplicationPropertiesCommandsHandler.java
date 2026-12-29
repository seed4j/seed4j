package com.seed4j.engine.properties;

import com.seed4j.api.Indentation;
import com.seed4j.api.error.Assert;
import com.seed4j.api.javaproperties.ApplicationProperties;
import com.seed4j.api.javaproperties.ApplicationProperty;
import com.seed4j.api.properties.Seed4JProjectFolder;
import java.util.function.Consumer;

public class FileSystemYamlApplicationPropertiesCommandsHandler {

  public void handle(Indentation indentation, Seed4JProjectFolder projectFolder, ApplicationProperties properties) {
    Assert.notNull("projectFolder", projectFolder);
    Assert.notNull("properties", properties);

    properties.get().forEach(setProperty(indentation, projectFolder));
  }

  private Consumer<ApplicationProperty> setProperty(Indentation indentation, Seed4JProjectFolder projectFolder) {
    return property ->
      new YamlFileApplicationPropertiesHandler(
        ApplicationPropertiesFilePaths.existingOrDefault(projectFolder, property.file(), ".yml"),
        indentation
      ).setValue(property.key(), property.value());
  }
}
