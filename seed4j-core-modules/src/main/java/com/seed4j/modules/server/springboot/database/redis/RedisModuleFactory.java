package com.seed4j.modules.server.springboot.database.redis;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.dockerComposeFile;
import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.javaDependency;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.api.Seed4JModule.toSrcMainDocker;
import static com.seed4j.api.Seed4JModule.toSrcMainJava;
import static com.seed4j.api.Seed4JModule.toSrcTestJava;
import static com.seed4j.modules.server.springboot.common.SpringBootLoggers.springMainLogger;
import static com.seed4j.modules.server.springboot.common.SpringBootLoggers.springTestLogger;
import static com.seed4j.modules.server.springboot.common.SpringBootProperties.SPRING_MAIN;
import static com.seed4j.modules.server.springboot.common.SpringBootProperties.SPRING_TEST;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentation;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;

import com.seed4j.api.LogLevel;
import com.seed4j.api.Seed4JModule;
import com.seed4j.api.docker.DockerImages;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.javadependency.JavaDependency;
import com.seed4j.api.javadependency.JavaDependencyScope;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.api.resource.Seed4JModuleServices;

class RedisModuleFactory {

  private static final Seed4JSource SOURCE = from("server/springboot/database/redis");

  private static final String REDIS_SECONDARY = "wire/redis/infrastructure/secondary";
  private static final String REFLECTIONS_GROUP = "org.reflections";
  private static final String SPRING_BOOT_GROUP = "org.springframework.boot";
  private final DockerImages dockerImages;

  RedisModuleFactory(Seed4JModuleServices services) {
    this.dockerImages = services.dockerImages();
  }

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    String packagePath = properties.packagePath();
    String packageName = properties.basePackage().get() + ".";

    // @formatter:off
    return moduleBuilder(properties)
      .with(documentation(documentationTitle("Redis"), SOURCE.template("redis.md")))
      .startupCommands()
        .dockerCompose("src/main/docker/redis.yml")
        .and()
      .context()
        .put("redisDockerImage", dockerImages.get("redis").fullName())
        .and()
      .javaDependencies()
        .addDependency(groupId(SPRING_BOOT_GROUP), artifactId("spring-boot-starter-data-redis"))
        .addDependency(reflectionsDependency())
        .addDependency(testContainerDependency())
        .and()
      .files()
        .add(SOURCE.template("redis.yml"), toSrcMainDocker().append("redis.yml"))
        .batch(SOURCE, toSrcMainJava().append(packagePath).append(REDIS_SECONDARY))
          .addTemplate("RedisDatabaseConfiguration.java")
          .addTemplate("JSR310DateConverters.java")
          .and()
          .nullMarkedJavaPackage(toSrcMainJava().append(packagePath).append(REDIS_SECONDARY))
        .add(
              SOURCE.template("JSR310DateConvertersTest.java"),
              toSrcTestJava().append(packagePath).append(REDIS_SECONDARY).append("JSR310DateConvertersTest.java")
            )
        .add(SOURCE.template("TestRedisManager.java"), toSrcTestJava().append(packagePath).append("TestRedisManager.java"))
        .and()
      .applicationProperties(SPRING_MAIN)
        .set(propertyKey("spring.data.redis.database"), propertyValue(0))
        .set(propertyKey("spring.data.redis.url"), propertyValue("redis://localhost:6379"))
        .and()
      .applicationProperties(SPRING_TEST)
        .set(propertyKey("spring.data.redis.url"), propertyValue("${TEST_REDIS_URL}"))
        .and()
      .springTestFactories()
        .append(propertyKey("org.springframework.context.ApplicationListener"), propertyValue(packageName + "TestRedisManager"))
        .and()
      .dockerComposeFile()
        .append(dockerComposeFile("src/main/docker/redis.yml"))
        .and()
      .with(springMainLogger(REFLECTIONS_GROUP, LogLevel.WARN))
      .with(springMainLogger("org.springframework.data.redis", LogLevel.WARN))
      .with(springTestLogger(REFLECTIONS_GROUP, LogLevel.WARN))
      .with(springTestLogger("redis.clients.jedis", LogLevel.WARN))
      .with(springTestLogger("com.github.dockerjava", LogLevel.WARN))
      .with(springTestLogger("org.testcontainers", LogLevel.WARN))
      .build();
    // @formatter:on
  }

  private JavaDependency testContainerDependency() {
    return javaDependency()
      .groupId("org.testcontainers")
      .artifactId("testcontainers")
      .versionSlug("testcontainers")
      .scope(JavaDependencyScope.TEST)
      .build();
  }

  private JavaDependency reflectionsDependency() {
    return javaDependency().groupId(REFLECTIONS_GROUP).artifactId("reflections").versionSlug("reflections").build();
  }
}
