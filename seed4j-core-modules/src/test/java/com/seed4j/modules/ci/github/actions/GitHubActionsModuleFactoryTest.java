package com.seed4j.modules.ci.github.actions;

import static com.seed4j.modules.shared.dependencies.Seed4JNodePackagesVersionSource.COMMON;
import static com.seed4j.test.Seed4JModulesAssertions.assertThatModuleWithFiles;
import static com.seed4j.test.Seed4JModulesAssertions.gradleBuildFile;
import static com.seed4j.test.Seed4JModulesAssertions.pomFile;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.nodejs.NodePackage;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.FakeSeed4JModuleServices;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class GitHubActionsModuleFactoryTest {

  private final FakeSeed4JModuleServices seed4JModuleServices = new FakeSeed4JModuleServices();
  private final GitHubActionsModuleFactory factory = new GitHubActionsModuleFactory(seed4JModuleServices);

  @Test
  void shouldBuildGitHubActionsMavenModule() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest()).build();
    mockNodeVersion();

    Seed4JModule module = factory.buildGitHubActionsMavenModule(properties);

    assertThatModuleWithFiles(module, pomFile()).hasFile(".github/workflows/github-actions.yml").matchingSavedSnapshot();
  }

  private void mockNodeVersion() {
    seed4JModuleServices.nodeVersions().put(COMMON.build(), new NodePackage("node", "44"));
  }

  @Test
  void shouldBuildGitHubActionsGradleModule() {
    Seed4JModuleProperties properties = Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest()).build();
    mockNodeVersion();

    Seed4JModule module = factory.buildGitHubActionsGradleModule(properties);

    assertThatModuleWithFiles(module, gradleBuildFile()).hasFile(".github/workflows/github-actions.yml").matchingSavedSnapshot();
  }
}
