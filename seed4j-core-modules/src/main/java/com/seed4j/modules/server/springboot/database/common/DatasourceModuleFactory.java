package com.seed4j.modules.server.springboot.database.common;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.dockerComposeFile;
import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.api.Seed4JModule.toSrcMainDocker;
import static com.seed4j.modules.server.springboot.common.SpringBootLoggers.springTestLogger;
import static com.seed4j.modules.server.springboot.common.SpringBootProperties.SPRING_MAIN;
import static com.seed4j.modules.server.springboot.common.SpringBootProperties.SPRING_TEST;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentation;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;

import com.seed4j.api.LogLevel;
import com.seed4j.api.Seed4JModule;
import com.seed4j.api.docker.DockerImageVersion;
import com.seed4j.api.docker.DockerImages;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.properties.Seed4JModuleProperties;
import java.util.function.Consumer;

/**
 * Generic parts of a Spring Boot datasource module, for any database described by {@link DatasourceProperties}.
 */
public final class DatasourceModuleFactory {

  private static final String SPRING_DATASOURCE_URL = "spring.datasource.url";
  private static final String SPRING_DATASOURCE_USERNAME = "spring.datasource.username";
  private static final String SPRING_DATASOURCE_PASSWORD = "spring.datasource.password";
  private static final String SPRING_DATASOURCE_DRIVER_CLASS_NAME = "spring.datasource.driver-class-name";

  private static final Seed4JSource SOURCE = from("server/springboot/database/datasource");

  private DatasourceModuleFactory() {}

  public static Consumer<Seed4JModule.Seed4JModuleBuilder> declareDockerComposeService(DatasourceProperties datasourceProperties) {
    return moduleBuilder ->
      moduleBuilder.dockerComposeFile().append(dockerComposeFile("src/main/docker/%s.yml".formatted(datasourceProperties.id())));
  }

  public static Consumer<Seed4JModule.Seed4JModuleBuilder> dockerContainer(
    DockerImages dockerImages,
    DatasourceProperties datasourceProperties,
    Seed4JSource dockerComposeTemplate
  ) {
    DockerImageVersion dockerImage = dockerImages.get(datasourceProperties.dockerImageName());

    // @formatter:off
    return moduleBuilder ->
      moduleBuilder
        .context()
          .put("srcMainDocker", "src/main/docker")
          .put("databaseType", datasourceProperties.id())
          .put(datasourceProperties.id() + "DockerImageWithVersion", dockerImage.fullName())
          .and()
        .with(documentation(documentationTitle(datasourceProperties.databaseName()), SOURCE.template("databaseType.md")))
        .startupCommands()
          .dockerCompose("src/main/docker/" + datasourceProperties.id() + ".yml")
          .and()
        .files()
          .add(dockerComposeTemplate, toSrcMainDocker().append(datasourceProperties.id() + ".yml"));
  }

  public static Consumer<Seed4JModule.Seed4JModuleBuilder> testcontainers(DockerImages dockerImages, Seed4JModuleProperties moduleProperties, DatasourceProperties datasourceProperties) {
    DockerImageVersion dockerImage = dockerImages.get(datasourceProperties.dockerImageName());

    // @formatter:off
    return moduleBuilder ->
      moduleBuilder
        .javaDependencies()
          .addDependency(datasourceProperties.testContainerDependency())
          .and()
        .applicationProperties(SPRING_TEST)
          .set(
            propertyKey(SPRING_DATASOURCE_URL),
            propertyValue("jdbc:tc:" + dockerImage.fullName() + ":///" + moduleProperties.projectBaseName().name())
          )
          .set(propertyKey(SPRING_DATASOURCE_USERNAME), propertyValue(moduleProperties.projectBaseName().name()))
          .set(propertyKey(SPRING_DATASOURCE_PASSWORD), propertyValue(""))
          .set(propertyKey(SPRING_DATASOURCE_DRIVER_CLASS_NAME), propertyValue("org.testcontainers.jdbc.ContainerDatabaseDriver"))
          .and()
        .with(springTestLogger("com.github.dockerjava", LogLevel.WARN))
        .with(springTestLogger("org.testcontainers", LogLevel.WARN));
  }

  public static Consumer<Seed4JModule.Seed4JModuleBuilder> connectionPool(DatasourceProperties datasourceProperties) {
    // @formatter:off
    return moduleBuilder ->
      moduleBuilder
        .javaDependencies()
          .addDependency(datasourceProperties.driverDependency())
          .addDependency(groupId("com.zaxxer"), artifactId("HikariCP"))
          .and()
        .applicationProperties(SPRING_MAIN)
          .set(propertyKey(SPRING_DATASOURCE_PASSWORD), propertyValue(""))
          .set(propertyKey("spring.datasource.type"), propertyValue("com.zaxxer.hikari.HikariDataSource"))
          .set(propertyKey("spring.datasource.hikari.poolName"), propertyValue("Hikari"))
          .set(propertyKey("spring.datasource.hikari.auto-commit"), propertyValue(false))
          .set(propertyKey(SPRING_DATASOURCE_DRIVER_CLASS_NAME), propertyValue(datasourceProperties.driverClassName()))
          .and()
        .applicationProperties(SPRING_TEST)
          .set(propertyKey("spring.datasource.hikari.maximum-pool-size"), propertyValue(2));
  }
}
