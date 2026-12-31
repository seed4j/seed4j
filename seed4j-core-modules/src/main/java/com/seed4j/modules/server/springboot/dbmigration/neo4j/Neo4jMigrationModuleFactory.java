package com.seed4j.modules.server.springboot.dbmigration.neo4j;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.api.Seed4JModule.versionSlug;
import static com.seed4j.modules.server.springboot.common.SpringBootProperties.SPRING_MAIN;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentation;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.properties.Seed4JModuleProperties;

class Neo4jMigrationModuleFactory {

  private static final Seed4JSource SOURCE = from("server/springboot/database/neo4j-migrations");

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .javaDependencies()
        .addDependency(groupId("eu.michael-simons.neo4j"), artifactId("neo4j-migrations-spring-boot-starter"), versionSlug("neo4j-migrations"))
        .and()
      .with(documentation(documentationTitle("Neo4j Migrations"), SOURCE.append("neo4j-migrations.md")))
      .applicationProperties(SPRING_MAIN)
        .set(propertyKey("org.neo4j.migrations.check-location"), propertyValue(false))
        .and()
      .build();
    // @formatter:on
  }
}
