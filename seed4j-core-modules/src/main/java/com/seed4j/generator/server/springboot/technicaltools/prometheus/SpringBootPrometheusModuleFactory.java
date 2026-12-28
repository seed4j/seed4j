package com.seed4j.generator.server.springboot.technicaltools.prometheus;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.generator.server.springboot.common.domain.SpringBootProperties.SPRING_MAIN;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.javabuild.GroupId;
import com.seed4j.api.properties.Seed4JModuleProperties;

class SpringBootPrometheusModuleFactory {

  private static final GroupId MICROMETER_GROUP = groupId("io.micrometer");

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .javaDependencies()
        .addDependency(MICROMETER_GROUP, artifactId("micrometer-registry-prometheus"))
        .and()
      .applicationProperties(SPRING_MAIN)
        .set(
          propertyKey("management.endpoints.web.exposure.include"),
          propertyValue("configprops", "env", "health", "info", "logfile", "loggers", "prometheus", "threaddump")
        )
        .set(propertyKey("management.endpoint.prometheus.access"), propertyValue("read-only"))
        .set(propertyKey("management.prometheus.metrics.export.enabled"), propertyValue(true))
        .and()
      .build();
    // @formatter:on
  }
}
