package com.seed4j.modules.ci.gitlab;

import static com.seed4j.test.Seed4JModulesAssertions.assertThatModule;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class GitLabCiModuleFactoryTest {

  private static final GitLabCiModuleFactory factory = new GitLabCiModuleFactory();

  @Test
  void shouldBuildGitLabCiMavenModule() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest()).build();

    Seed4JModule module = factory.buildGitLabCiMavenModule(properties);

    assertThatModule(module).hasFiles(".gitlab-ci.yml");
  }

  @Test
  void shouldBuildGitLabCiGradleModule() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest()).build();

    Seed4JModule module = factory.buildGitLabCiGradleModule(properties);

    assertThatModule(module).hasFiles(".gitlab-ci.yml");
  }
}
