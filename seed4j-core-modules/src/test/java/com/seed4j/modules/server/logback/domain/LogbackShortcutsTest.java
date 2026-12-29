package com.seed4j.modules.server.logback.domain;

import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.path;
import static com.seed4j.modules.server.logback.domain.LogbackShortcuts.logbackLogger;
import static com.seed4j.test.Seed4JModulesAssertions.assertThatModule;
import static com.seed4j.test.Seed4JModulesAssertions.assertThatModuleWithFiles;
import static com.seed4j.test.Seed4JModulesAssertions.testLogbackFile;

import com.seed4j.api.LogLevel;
import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import com.seed4j.test.Seed4JModulesFixture;
import com.seed4j.test.TestFileUtils;
import org.junit.jupiter.api.Test;

@UnitTest
class LogbackShortcutsTest {

  @Test
  void shouldAddLoggerBeforeNeedle() {
    Seed4JModule module = moduleBuilder(properties())
      .with(logbackLogger(path("src/test/resources/logback.xml"), "org.hibernate", LogLevel.WARN))
      .build();

    assertThatModuleWithFiles(module, testLogbackFile())
      .hasFile("src/test/resources/logback.xml")
      .containing(
        """
          <logger name="org.hibernate" level="WARN" />
          <!-- seed4j-needle-logback-add-log -->
        """
      );
  }

  @Test
  void shouldIgnoreMissingLogbackFile() {
    Seed4JModule module = moduleBuilder(properties())
      .with(logbackLogger(path("src/test/resources/logback-test.xml"), "org.hibernate", LogLevel.WARN))
      .build();

    assertThatModule(module).doNotHaveFiles("src/test/resources/logback-test.xml");
  }

  private static Seed4JModuleProperties properties() {
    return Seed4JModulesFixture.propertiesBuilder(TestFileUtils.tmpDirForTest()).build();
  }
}
