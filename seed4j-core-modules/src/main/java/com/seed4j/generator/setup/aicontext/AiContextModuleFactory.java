package com.seed4j.generator.setup.aicontext;

import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.to;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.properties.Seed4JModuleProperties;

class AiContextModuleFactory {

  private static final Seed4JSource SOURCE = from("setup/aicontext");

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .files()
        .add(SOURCE.template("AGENTS.md"), to("AGENTS.md"))
        .add(SOURCE.file("CLAUDE.md"), to("CLAUDE.md"))
        .and()
      .build();
    // @formatter:on
  }
}
