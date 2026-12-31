package com.seed4j.modules.shared.lintstaged;

import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.modules.shared.lintstaged.LintStagedShortcuts.preCommitActions;
import static com.seed4j.modules.shared.lintstaged.LintStagedShortcuts.preCommitCommands;
import static com.seed4j.modules.shared.lintstaged.LintStagedShortcuts.stagedFilesFilter;
import static com.seed4j.test.Seed4JModulesAssertions.assertThatModuleWithFiles;
import static com.seed4j.test.Seed4JModulesAssertions.lintStagedConfigFile;

import com.seed4j.api.Seed4JModule;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class LintStagedShortcutsTest {

  @Test
  void shouldReplaceDefaultLintStagedEntry() {
    Seed4JModule module = moduleBuilder(Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest()).build())
      .with(preCommitActions(stagedFilesFilter("*.java"), preCommitCommands("prettier --write")))
      .build();

    // @formatter:off
    assertThatModuleWithFiles(module, lintStagedConfigFile())
      .hasFile(".lintstagedrc.cjs")
        .containing("""
          module.exports = {
            '*.java': 'prettier --write',
          };
          """)
        .notContaining("default configuration");
    // @formatter:on
  }
}
