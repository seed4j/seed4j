package com.seed4j.modules.server.springboot.database.common;

import com.seed4j.api.docker.DockerImageName;
import com.seed4j.api.error.Assert;
import com.seed4j.api.javadependency.JavaDependency;
import org.jspecify.annotations.Nullable;

public final class DatasourceProperties {

  private final String id;
  private final String databaseName;
  private final JavaDependency driverDependency;
  private final String driverClassName;
  private final DockerImageName dockerImageName;
  private final JavaDependency testContainerDependency;

  private DatasourceProperties(DatasourcePropertiesBuilder builder) {
    Assert.notNull("id", builder.id);
    Assert.notNull("databaseName", builder.databaseName);
    Assert.notNull("driverDependency", builder.driverDependency);
    Assert.notNull("driverClassName", builder.driverClassName);
    Assert.notNull("dockerImageName", builder.dockerImageName);
    Assert.notNull("testContainerDependency", builder.testContainerDependency);

    this.id = builder.id;
    this.databaseName = builder.databaseName;
    this.driverDependency = builder.driverDependency;
    this.driverClassName = builder.driverClassName;
    this.dockerImageName = builder.dockerImageName;
    this.testContainerDependency = builder.testContainerDependency;
  }

  public static DatasourcePropertiesIdBuilder builder() {
    return new DatasourcePropertiesBuilder();
  }

  public String id() {
    return id;
  }

  public String databaseName() {
    return databaseName;
  }

  public JavaDependency driverDependency() {
    return driverDependency;
  }

  public String driverClassName() {
    return driverClassName;
  }

  public DockerImageName dockerImageName() {
    return dockerImageName;
  }

  public JavaDependency testContainerDependency() {
    return testContainerDependency;
  }

  public sealed interface DatasourcePropertiesIdBuilder permits DatasourcePropertiesBuilder {
    DatasourcePropertiesDatabaseNameBuilder id(String id);
  }

  public sealed interface DatasourcePropertiesDatabaseNameBuilder permits DatasourcePropertiesBuilder {
    DatasourcePropertiesDriverDependencyBuilder databaseName(String databaseName);
  }

  public sealed interface DatasourcePropertiesDriverDependencyBuilder permits DatasourcePropertiesBuilder {
    DatasourcePropertiesDriverClassNameBuilder driverDependency(JavaDependency driverDependency);
  }

  public sealed interface DatasourcePropertiesDriverClassNameBuilder permits DatasourcePropertiesBuilder {
    DatasourcePropertiesDockerImageNameBuilder driverClassName(String driverClassName);
  }

  public sealed interface DatasourcePropertiesDockerImageNameBuilder permits DatasourcePropertiesBuilder {
    DatasourcePropertiesTestContainerDependencyBuilder dockerImageName(DockerImageName dockerImageName);
  }

  public sealed interface DatasourcePropertiesTestContainerDependencyBuilder permits DatasourcePropertiesBuilder {
    DatasourceProperties testContainerDependency(JavaDependency testContainerDependency);
  }

  private static final class DatasourcePropertiesBuilder
    implements
      DatasourcePropertiesIdBuilder,
      DatasourcePropertiesDatabaseNameBuilder,
      DatasourcePropertiesDriverDependencyBuilder,
      DatasourcePropertiesDriverClassNameBuilder,
      DatasourcePropertiesDockerImageNameBuilder,
      DatasourcePropertiesTestContainerDependencyBuilder
  {

    private @Nullable String id;
    private @Nullable String databaseName;
    private @Nullable JavaDependency driverDependency;
    private @Nullable String driverClassName;
    private @Nullable DockerImageName dockerImageName;
    private @Nullable JavaDependency testContainerDependency;

    @Override
    public DatasourcePropertiesDatabaseNameBuilder id(String id) {
      this.id = id;

      return this;
    }

    @Override
    public DatasourcePropertiesDriverDependencyBuilder databaseName(String databaseName) {
      this.databaseName = databaseName;

      return this;
    }

    @Override
    public DatasourcePropertiesDriverClassNameBuilder driverDependency(JavaDependency driverDependency) {
      this.driverDependency = driverDependency;

      return this;
    }

    @Override
    public DatasourcePropertiesDockerImageNameBuilder driverClassName(String driverClassName) {
      this.driverClassName = driverClassName;

      return this;
    }

    @Override
    public DatasourcePropertiesTestContainerDependencyBuilder dockerImageName(DockerImageName dockerImageName) {
      this.dockerImageName = dockerImageName;

      return this;
    }

    @Override
    public DatasourceProperties testContainerDependency(JavaDependency testContainerDependency) {
      this.testContainerDependency = testContainerDependency;

      return new DatasourceProperties(this);
    }
  }
}
