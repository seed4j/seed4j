package com.seed4j.api.mavenplugin;

import com.seed4j.api.error.Assert;
import com.seed4j.api.javabuild.command.AddDirectMavenPlugin;
import com.seed4j.api.javabuild.command.AddMavenPlugin;
import com.seed4j.api.javabuild.command.AddMavenPluginManagement;
import com.seed4j.api.javabuild.command.AddMavenPluginOptionalBuilder;
import com.seed4j.api.javabuild.command.AddMavenPluginPluginBuilder;
import com.seed4j.api.javabuild.command.JavaBuildCommand;
import com.seed4j.api.javabuild.command.JavaBuildCommands;
import com.seed4j.api.javabuildprofile.BuildProfileId;
import com.seed4j.api.javadependency.JavaDependenciesVersions;
import com.seed4j.api.javadependency.JavaDependency;
import com.seed4j.api.javadependency.JavaDependencyVersion;
import com.seed4j.api.javadependency.ProjectJavaDependencies;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

public final class Seed4JModuleMavenPlugins {

  private final Collection<MavenPlugin> pluginsManagement;
  private final Collection<MavenPlugin> plugins;

  private Seed4JModuleMavenPlugins(Seed4JModuleMavenPluginsBuilder<?> builder) {
    pluginsManagement = builder.pluginsManagement;
    plugins = builder.plugins;
  }

  public static <T> Seed4JModuleMavenPluginsBuilder<T> builder(T parentModuleBuilder) {
    return new Seed4JModuleMavenPluginsBuilder<>(parentModuleBuilder);
  }

  public JavaBuildCommands buildChanges(JavaDependenciesVersions versions, ProjectJavaDependencies projectJavaDependencies) {
    return buildChanges(versions, projectJavaDependencies, Optional.empty());
  }

  public JavaBuildCommands buildChanges(
    JavaDependenciesVersions versions,
    ProjectJavaDependencies projectJavaDependencies,
    BuildProfileId buildProfile
  ) {
    Assert.notNull("buildProfile", buildProfile);
    return buildChanges(versions, projectJavaDependencies, Optional.of(buildProfile));
  }

  private JavaBuildCommands buildChanges(
    JavaDependenciesVersions versions,
    ProjectJavaDependencies projectJavaDependencies,
    Optional<BuildProfileId> buildProfile
  ) {
    Assert.notNull("versions", versions);
    Assert.notNull("projectJavaDependencies", projectJavaDependencies);

    Stream<JavaBuildCommand> managementCommands = pluginsManagement
      .stream()
      .map(toAddMavenPlugin(versions, projectJavaDependencies, buildProfile, AddMavenPluginManagement::builder));
    Stream<JavaBuildCommand> pluginsCommands = plugins
      .stream()
      .map(toAddMavenPlugin(versions, projectJavaDependencies, buildProfile, AddDirectMavenPlugin::builder));

    return new JavaBuildCommands(Stream.concat(managementCommands, pluginsCommands).toList());
  }

  private static <C extends AddMavenPlugin> Function<MavenPlugin, C> toAddMavenPlugin(
    JavaDependenciesVersions versions,
    ProjectJavaDependencies projectDependencies,
    Optional<BuildProfileId> buildProfile,
    Supplier<AddMavenPluginPluginBuilder<C>> builderFactory
  ) {
    return plugin -> {
      AddMavenPluginOptionalBuilder<C> commandBuilder = builderFactory.get().plugin(plugin);
      buildProfile.ifPresent(commandBuilder::buildProfile);
      plugin
        .dependencies()
        .stream()
        .flatMap(toDependencyVersion(versions, projectDependencies))
        .forEach(commandBuilder::addDependencyVersion);
      plugin.versionSlug().map(versions::get).ifPresent(commandBuilder::pluginVersion);
      return commandBuilder.build();
    };
  }

  private static Function<JavaDependency, Stream<JavaDependencyVersion>> toDependencyVersion(
    JavaDependenciesVersions versions,
    ProjectJavaDependencies projectDependencies
  ) {
    return dependency -> dependency.version().flatMap(JavaDependency.toVersion(versions, projectDependencies)).stream();
  }

  public static final class Seed4JModuleMavenPluginsBuilder<T> {

    private final T parentModuleBuilder;
    private final Collection<MavenPlugin> pluginsManagement = new ArrayList<>();
    private final Collection<MavenPlugin> plugins = new ArrayList<>();

    private Seed4JModuleMavenPluginsBuilder(T parentModuleBuilder) {
      Assert.notNull("parentModuleBuilder", parentModuleBuilder);

      this.parentModuleBuilder = parentModuleBuilder;
    }

    public Seed4JModuleMavenPluginsBuilder<T> pluginManagement(MavenPlugin pluginManagement) {
      Assert.notNull("pluginManagement", pluginManagement);

      pluginsManagement.add(pluginManagement);

      return this;
    }

    public Seed4JModuleMavenPluginsBuilder<T> plugin(MavenPlugin plugin) {
      Assert.notNull("plugin", plugin);

      plugins.add(plugin);

      return this;
    }

    public T and() {
      return parentModuleBuilder;
    }

    public Seed4JModuleMavenPlugins build() {
      return new Seed4JModuleMavenPlugins(this);
    }
  }
}
