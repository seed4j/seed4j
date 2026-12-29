package com.seed4j.generator.server.springboot.cache.caffeine;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.documentationTitle;
import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.moduleBuilder;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.properties.Seed4JModuleProperties;

class CaffeineCacheModuleFactory {

  private static final Seed4JSource SOURCE = from("server/springboot/cache/caffeine");

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .documentation(documentationTitle("Caffeine"), SOURCE.template("caffeine.md"))
      .javaDependencies()
        .addDependency(groupId("com.github.ben-manes.caffeine"), artifactId("caffeine"))
        .and()
      .build();
    // @formatter:on
  }
}
