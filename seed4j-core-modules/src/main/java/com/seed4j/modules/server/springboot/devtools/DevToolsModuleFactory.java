package com.seed4j.modules.server.springboot.devtools;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.modules.server.springboot.common.SpringBootProperties.SPRING_LOCAL;
import static com.seed4j.modules.server.springboot.common.SpringBootProperties.SPRING_MAIN;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentation;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.javabuild.GroupId;
import com.seed4j.api.javadependency.JavaDependency;
import com.seed4j.api.javadependency.JavaDependencyScope;
import com.seed4j.api.properties.Seed4JModuleProperties;

class DevToolsModuleFactory {

  private static final GroupId SPRING_GROUP = groupId("org.springframework.boot");

  private static final Seed4JSource SOURCE = from("server/springboot/devtools");

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .with(documentation(documentationTitle("Dev tools"), SOURCE.template("devtools.md")))
      .javaDependencies()
        .addDependency(springBootDevtoolsDependency())
        .and()
      .applicationProperties(SPRING_MAIN)
        .set(propertyKey("spring.devtools.restart.enabled"), propertyValue(false))
        .and()
      .applicationProperties(SPRING_LOCAL)
        .set(propertyKey("spring.devtools.restart.enabled"), propertyValue(true))
        .and()
      .build();
    // @formatter:on
  }

  private JavaDependency springBootDevtoolsDependency() {
    return JavaDependency.builder()
      .groupId(SPRING_GROUP)
      .artifactId(artifactId("spring-boot-devtools"))
      .scope(JavaDependencyScope.RUNTIME)
      .optional()
      .build();
  }
}
