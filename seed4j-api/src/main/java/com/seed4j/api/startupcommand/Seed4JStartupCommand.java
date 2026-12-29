package com.seed4j.api.startupcommand;

public sealed interface Seed4JStartupCommand permits DockerComposeStartupCommandLine, GradleStartupCommandLine, MavenStartupCommandLine {
  StartupCommandLine commandLine();
}
