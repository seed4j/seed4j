package com.seed4j.api.javabuildprofile;

import com.seed4j.api.error.Assert;
import com.seed4j.api.gradleplugin.GradleCommunityProfilePlugin;
import com.seed4j.api.gradleplugin.GradleCorePlugin;
import com.seed4j.api.gradleplugin.GradleProfilePlugin;
import com.seed4j.api.javabuild.command.AddGradlePlugin;
import com.seed4j.api.javabuild.command.AddGradlePlugin.AddGradlePluginOptionalBuilder;
import com.seed4j.api.javabuild.command.JavaBuildCommand;
import com.seed4j.api.javabuild.command.JavaBuildCommands;
import com.seed4j.api.javadependency.JavaDependenciesVersions;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Function;

public final class Seed4JModuleGradleProfilePlugins {

  private final Collection<GradleProfilePlugin> plugins;

  public Seed4JModuleGradleProfilePlugins(Seed4JModuleGradleProfilePluginBuilder builder) {
    Assert.notNull("builder", builder);

    this.plugins = builder.plugins;
  }

  public static Seed4JModuleGradleProfilePluginBuilder builder(Seed4JModuleJavaBuildProfile.Seed4JModuleJavaBuildProfileBuilder module) {
    return new Seed4JModuleGradleProfilePluginBuilder(module);
  }

  public JavaBuildCommands buildChanges(JavaDependenciesVersions versions, BuildProfileId buildProfile) {
    Assert.notNull("versions", versions);
    Assert.notNull("buildProfile", buildProfile);

    return new JavaBuildCommands(
      plugins
        .stream()
        .map(toCommands(versions, Optional.of(buildProfile)))
        .toList()
    );
  }

  private Function<GradleProfilePlugin, JavaBuildCommand> toCommands(
    JavaDependenciesVersions versions,
    Optional<BuildProfileId> buildProfile
  ) {
    return plugin ->
      switch (plugin) {
        case GradleCorePlugin gradleCorePlugin -> mapCorePlugin(gradleCorePlugin, versions, buildProfile);
        case GradleCommunityProfilePlugin gradleCommunityProfilePlugin -> mapCommunityProfilePlugin(
          gradleCommunityProfilePlugin,
          versions,
          buildProfile
        );
      };
  }

  private JavaBuildCommand mapCorePlugin(
    GradleCorePlugin plugin,
    JavaDependenciesVersions versions,
    Optional<BuildProfileId> buildProfile
  ) {
    AddGradlePluginOptionalBuilder commandBuilder = AddGradlePlugin.builder().plugin(plugin);
    buildProfile.ifPresent(commandBuilder::buildProfile);
    plugin.toolVersionSlug().map(versions::get).ifPresent(commandBuilder::toolVersion);
    return commandBuilder.build();
  }

  private JavaBuildCommand mapCommunityProfilePlugin(
    GradleCommunityProfilePlugin gradleCommunityProfilePlugin,
    JavaDependenciesVersions versions,
    Optional<BuildProfileId> buildProfile
  ) {
    AddGradlePluginOptionalBuilder commandBuilder = AddGradlePlugin.builder().plugin(gradleCommunityProfilePlugin);
    buildProfile.ifPresent(commandBuilder::buildProfile);
    gradleCommunityProfilePlugin.versionSlug().map(versions::get).ifPresent(commandBuilder::pluginVersion);
    return commandBuilder.build();
  }

  public static final class Seed4JModuleGradleProfilePluginBuilder {

    private final Seed4JModuleJavaBuildProfile.Seed4JModuleJavaBuildProfileBuilder module;
    private final Collection<GradleProfilePlugin> plugins = new ArrayList<>();

    private Seed4JModuleGradleProfilePluginBuilder(Seed4JModuleJavaBuildProfile.Seed4JModuleJavaBuildProfileBuilder module) {
      Assert.notNull("module", module);

      this.module = module;
    }

    public Seed4JModuleGradleProfilePluginBuilder plugin(GradleProfilePlugin plugin) {
      Assert.notNull("plugin", plugin);

      plugins.add(plugin);

      return this;
    }

    public Seed4JModuleJavaBuildProfile.Seed4JModuleJavaBuildProfileBuilder and() {
      return module;
    }

    public Seed4JModuleGradleProfilePlugins build() {
      return new Seed4JModuleGradleProfilePlugins(this);
    }
  }
}
