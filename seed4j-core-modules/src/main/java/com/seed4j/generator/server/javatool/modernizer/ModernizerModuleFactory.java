package com.seed4j.generator.server.javatool.modernizer;

import static com.seed4j.api.Seed4JModule.gradleCommunityPlugin;
import static com.seed4j.api.Seed4JModule.mavenPlugin;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.pluginExecution;
import static com.seed4j.api.mavenplugin.MavenBuildPhase.VERIFY;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.gradleplugin.GradleMainBuildPlugin;
import com.seed4j.api.mavenplugin.MavenPlugin;
import com.seed4j.api.properties.Seed4JModuleProperties;

class ModernizerModuleFactory {

  private static final String MODERNIZER = "modernizer";

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .mavenPlugins()
        .pluginManagement(modernizerMavenPluginManagement())
        .plugin(modernizerMavenPlugin().build())
        .and()
      .gradlePlugins()
        .plugin(modernizerGradlePlugin())
        .and()
      .build();
    // @formatter:on
  }

  private MavenPlugin.MavenPluginOptionalBuilder modernizerMavenPlugin() {
    return mavenPlugin().groupId("org.gaul").artifactId("modernizer-maven-plugin");
  }

  private MavenPlugin modernizerMavenPluginManagement() {
    return modernizerMavenPlugin()
      .versionSlug("modernizer-maven-plugin")
      .configuration(
        """
        <javaVersion>${java.version}</javaVersion>
        <failOnViolations>true</failOnViolations>
        """
      )
      .addExecution(pluginExecution().goals(MODERNIZER).id(MODERNIZER).phase(VERIFY))
      .build();
  }

  private GradleMainBuildPlugin modernizerGradlePlugin() {
    return gradleCommunityPlugin()
      .id("com.github.andygoossens.modernizer")
      .pluginSlug(MODERNIZER)
      .versionSlug(MODERNIZER)
      .configuration(
        """
        modernizer {
          failOnViolations = true
          includeTestClasses = true
        }
        """
      )
      .build();
  }
}
