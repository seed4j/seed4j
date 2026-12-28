package com.seed4j.api.javabuild.command;

import com.seed4j.api.javabuild.VersionSlug;
import com.seed4j.api.javadependency.DependencyId;
import com.seed4j.api.javadependency.JavaDependency;
import com.seed4j.api.javadependency.JavaDependencyVersion;
import com.seed4j.api.mavenplugin.MavenPlugin;
import com.seed4j.api.mavenplugin.MavenPluginConfiguration;
import com.seed4j.api.mavenplugin.MavenPluginExecution;
import java.util.Collection;
import java.util.Optional;

public interface AddMavenPlugin {
  MavenPlugin plugin();

  default Optional<VersionSlug> versionSlug() {
    return plugin().versionSlug();
  }

  default Optional<MavenPluginConfiguration> configuration() {
    return plugin().configuration();
  }

  default boolean extensions() {
    return plugin().extensions();
  }

  default Collection<MavenPluginExecution> executions() {
    return plugin().executions();
  }

  default Collection<JavaDependency> dependencies() {
    return plugin().dependencies();
  }

  default DependencyId dependencyId() {
    return plugin().dependencyId();
  }

  Optional<JavaDependencyVersion> pluginVersion();
}
