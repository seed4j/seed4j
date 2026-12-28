package com.seed4j.generator.server.micronaut.management;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.generator.server.micronaut.common.domain.MicronautProperties.MICRONAUT_MAIN;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.properties.Seed4JModuleProperties;

class MicronautManagementModuleFactory {

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    return moduleBuilder(properties)
      .javaDependencies()
      .addDependency(groupId("io.micronaut"), artifactId("micronaut-management"))
      .and()
      .applicationProperties(MICRONAUT_MAIN)
      .set(propertyKey("endpoints.all.enabled"), propertyValue(true))
      .set(propertyKey("endpoints.all.path"), propertyValue("/management"))
      .set(propertyKey("endpoints.health.enabled"), propertyValue(true))
      .set(propertyKey("endpoints.health.sensitive"), propertyValue(false))
      .set(propertyKey("endpoints.info.enabled"), propertyValue(true))
      .set(propertyKey("endpoints.info.sensitive"), propertyValue(false))
      .and()
      .build();
  }
}
