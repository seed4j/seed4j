package com.seed4j.generator.server.micronaut.cache;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.generator.server.micronaut.common.domain.MicronautProperties.MICRONAUT_MAIN;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.properties.Seed4JModuleProperties;

class MicronautCacheModuleFactory {

  Seed4JModule buildCaffeineModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    return moduleBuilder(properties)
      .javaDependencies()
      .addDependency(groupId("io.micronaut.cache"), artifactId("micronaut-cache-caffeine"))
      .and()
      .applicationProperties(MICRONAUT_MAIN)
      .set(propertyKey("micronaut.caches.default.maximum-size"), propertyValue(100))
      .and()
      .build();
  }

  Seed4JModule buildRedisModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    return moduleBuilder(properties)
      .javaDependencies()
      .addDependency(groupId("io.micronaut.cache"), artifactId("micronaut-cache-redis"))
      .addDependency(groupId("io.micronaut.redis"), artifactId("micronaut-redis-lettuce"))
      .and()
      .applicationProperties(MICRONAUT_MAIN)
      .set(propertyKey("redis.uri"), propertyValue("redis://localhost:6379"))
      .and()
      .build();
  }
}
