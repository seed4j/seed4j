package com.seed4j.generator.setup.aicontext;

import static com.seed4j.module.domain.Seed4JModule.from;
import static com.seed4j.module.domain.Seed4JModule.moduleBuilder;
import static com.seed4j.module.domain.Seed4JModule.to;

import com.seed4j.module.domain.Seed4JModule;
import com.seed4j.module.domain.file.Seed4JSource;
import com.seed4j.module.domain.properties.Seed4JModuleProperties;
import com.seed4j.shared.error.domain.Assert;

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
