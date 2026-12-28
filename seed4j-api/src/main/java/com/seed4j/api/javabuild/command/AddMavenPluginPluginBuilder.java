package com.seed4j.api.javabuild.command;

import com.seed4j.api.mavenplugin.MavenPlugin;

public interface AddMavenPluginPluginBuilder<T extends AddMavenPlugin> {
  AddMavenPluginOptionalBuilder<T> plugin(MavenPlugin plugin);
}
