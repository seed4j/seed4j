package com.seed4j.modules.client.hexagonaldocumentation;

import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentation;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.properties.Seed4JModuleProperties;

class FrontHexagonalDocumentationModuleFactory {

  public static final Seed4JSource SOURCE = from("client/common/hexagonal-documentation");

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    return moduleBuilder(properties)
      .with(documentation(documentationTitle("Front hexagonal architecture"), SOURCE.template("front-hexagonal-architecture.md")))
      .build();
  }
}
