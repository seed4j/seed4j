package com.seed4j.generator.server.springboot.cache.simple;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.toSrcMainJava;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.properties.Seed4JModuleProperties;

class SimpleCacheModuleFactory {

  private static final Seed4JSource SOURCE = from("server/springboot/cache/simple/src/");

  private static final String CACHE_SECONDARY = "wire/cache/infrastructure/secondary";

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .javaDependencies()
        .addDependency(groupId("org.springframework.boot"), artifactId("spring-boot-starter-cache"))
        .and()
      .files()
        .add(
          SOURCE.template("CacheConfiguration.java"),
          toSrcMainJava().append(properties.packagePath()).append(CACHE_SECONDARY).append("CacheConfiguration.java")
        )
        .nullMarkedJavaPackage(toSrcMainJava().append(properties.packagePath()).append(CACHE_SECONDARY))
        .and()
      .build();
    // @formatter:on
  }
}
