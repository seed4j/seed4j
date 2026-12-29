package com.seed4j.generator.ci.gitlab;

import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.to;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.properties.Seed4JModuleProperties;

class GitLabCiModuleFactory {

  private static final Seed4JSource SOURCE = from("ci/gitlab");

  Seed4JModule buildGitLabCiMavenModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .files()
        .add(SOURCE.template(".gitlab-ci-maven.yml.mustache"), to(".gitlab-ci.yml"))
        .and()
      .build();
    // @formatter:on
  }

  Seed4JModule buildGitLabCiGradleModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    return moduleBuilder(properties).files().add(SOURCE.template(".gitlab-ci-gradle.yml.mustache"), to(".gitlab-ci.yml")).and().build();
  }
}
