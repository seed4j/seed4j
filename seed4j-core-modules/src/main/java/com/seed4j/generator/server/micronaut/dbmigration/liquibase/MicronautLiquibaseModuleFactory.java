package com.seed4j.generator.server.micronaut.dbmigration.liquibase;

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

class MicronautLiquibaseModuleFactory {

  private static final Seed4JSource SOURCE = from("server/micronaut/dbmigration/liquibase");
  private static final Seed4JDestination LIQUIBASE_CHANGELOG_DESTINATION = to("src/main/resources/db/changelog");

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    return moduleBuilder(properties)
      .files()
      .add(SOURCE.template("master.xml"), LIQUIBASE_CHANGELOG_DESTINATION.append("master.xml"))
      .and()
      .javaDependencies()
      .addDependency(groupId("io.micronaut.liquibase"), artifactId("micronaut-liquibase"))
      .and()
      .applicationProperties(MICRONAUT_MAIN)
      .set(propertyKey("liquibase.datasources.default.change-log"), propertyValue("classpath:db/changelog/master.xml"))
      .and()
      .build();
  }
}
