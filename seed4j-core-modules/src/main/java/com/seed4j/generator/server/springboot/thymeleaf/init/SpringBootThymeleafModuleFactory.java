package com.seed4j.generator.server.springboot.thymeleaf.init;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.javaDependency;
import static com.seed4j.api.Seed4JModule.moduleBuilder;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.javabuild.GroupId;
import com.seed4j.api.properties.Seed4JModuleProperties;

class SpringBootThymeleafModuleFactory {

  private static final GroupId SPRING_GROUP = groupId("org.springframework.boot");

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .javaDependencies()
        .addDependency(SPRING_GROUP, artifactId("spring-boot-starter-thymeleaf"))
        .addDependency(javaDependency().groupId("nz.net.ultraq.thymeleaf").artifactId("thymeleaf-layout-dialect").versionSlug("thymeleaf-layout-dialect.version").build())
        .and()
      .build();
    // @formatter:on
  }
}
