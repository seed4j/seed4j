package com.seed4j.generator.server.micronaut.dbmigration.flyway;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.api.Seed4JModule.to;
import static com.seed4j.generator.server.micronaut.common.domain.MicronautProperties.MICRONAUT_MAIN;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JDestination;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.properties.Seed4JModuleProperties;

class MicronautFlywayModuleFactory {

  private static final Seed4JSource SOURCE = from("server/micronaut/dbmigration/flyway");
  private static final Seed4JDestination FLYWAY_CHANGELOG_DESTINATION = to("src/main/resources/db/migration");

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    return moduleBuilder(properties)
      .files()
      .add(SOURCE.file("gitkeep"), FLYWAY_CHANGELOG_DESTINATION.append(".gitkeep"))
      .and()
      .javaDependencies()
      .addDependency(groupId("io.micronaut.flyway"), artifactId("micronaut-flyway"))
      .and()
      .applicationProperties(MICRONAUT_MAIN)
      .set(propertyKey("flyway.datasources.default.enabled"), propertyValue(true))
      .and()
      .build();
  }
}
