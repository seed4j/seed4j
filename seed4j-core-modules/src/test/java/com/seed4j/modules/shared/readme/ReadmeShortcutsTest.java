package com.seed4j.modules.shared.readme;

import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentation;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.localEnvironment;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.prerequisites;
import static com.seed4j.test.Seed4JModulesAssertions.assertThatModuleWithFiles;
import static com.seed4j.test.Seed4JModulesAssertions.readmeFile;

import com.seed4j.api.Seed4JModule;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class ReadmeShortcutsTest {

  @Test
  void shouldAddDocumentationLinkedFromReadme() {
    Seed4JModule module = moduleBuilder(Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest()).build())
      .with(documentation(documentationTitle("Cucumber integration"), from("server/springboot/cucumber").template("cucumber.md")))
      .build();

    // @formatter:off
    assertThatModuleWithFiles(module, readmeFile())
      .hasFiles("documentation/cucumber-integration.md")
      .hasFile("README.md")
        .containing("- [Cucumber integration](documentation/cucumber-integration.md)\n\n<!-- seed4j-needle-documentation -->");
    // @formatter:on
  }

  @Test
  void shouldAddLocalEnvironmentAndPrerequisitesToReadme() {
    Seed4JModule module = moduleBuilder(Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest()).build())
      .with(localEnvironment(localEnvironment("- [Local server](http://localhost:8080)")))
      .with(prerequisites("- Java 25"))
      .build();

    // @formatter:off
    assertThatModuleWithFiles(module, readmeFile())
      .hasFile("README.md")
        .containing("- [Local server](http://localhost:8080)\n\n<!-- seed4j-needle-localEnvironment -->")
        .containing("## Prerequisites\n- Java 25");
    // @formatter:on
  }
}
