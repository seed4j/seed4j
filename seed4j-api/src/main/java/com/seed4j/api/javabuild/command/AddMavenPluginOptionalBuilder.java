package com.seed4j.api.javabuild.command;

import com.seed4j.api.javabuildprofile.BuildProfileId;
import com.seed4j.api.javadependency.JavaDependencyVersion;

public interface AddMavenPluginOptionalBuilder<T extends AddMavenPlugin> {
  AddMavenPluginOptionalBuilder<T> pluginVersion(JavaDependencyVersion version);

  AddMavenPluginOptionalBuilder<T> buildProfile(BuildProfileId buildProfile);

  AddMavenPluginOptionalBuilder<T> addDependencyVersion(JavaDependencyVersion javaDependencyVersion);

  T build();
}
