package com.seed4j.generator.server.springboot.technicaltools.actuator;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.generator.server.springboot.common.domain.SpringBootProperties.SPRING_LOCAL;
import static com.seed4j.generator.server.springboot.common.domain.SpringBootProperties.SPRING_MAIN;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.javabuild.GroupId;
import com.seed4j.api.properties.Seed4JModuleProperties;

class SpringBootActuatorModuleFactory {

  private static final GroupId SPRING_GROUP = groupId("org.springframework.boot");

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .javaDependencies()
        .addDependency(SPRING_GROUP, artifactId("spring-boot-starter-actuator"))
        .and()
      .applicationProperties(SPRING_MAIN)
        .set(propertyKey("management.endpoints.web.base-path"), propertyValue("/management"))
        .set(
          propertyKey("management.endpoints.web.exposure.include"),
          propertyValue("configprops", "env", "health", "info", "logfile", "loggers", "threaddump")
        )
        .set(propertyKey("management.endpoint.health.probes.enabled"), propertyValue(true))
        .set(propertyKey("management.endpoint.health.show-details"), propertyValue("always"))
        .set(propertyKey("management.endpoint.health.access"), propertyValue("read-only"))
        .set(propertyKey("management.endpoints.access.default"), propertyValue("none"))
        .set(propertyKey("management.endpoints.jmx.exposure.exclude"), propertyValue("*"))
        .and()
      .applicationProperties(SPRING_LOCAL)
        .set(propertyKey("management.endpoints.web.exposure.include"), propertyValue("*"))
        .set(propertyKey("management.endpoints.access.default"), propertyValue("unrestricted"))
        .and()
      .build();
    // @formatter:on
  }
}
