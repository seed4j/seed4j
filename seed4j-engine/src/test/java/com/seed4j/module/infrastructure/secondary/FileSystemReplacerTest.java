package com.seed4j.module.infrastructure.secondary;

import static com.seed4j.api.replacement.ReplacementCondition.*;
import static com.seed4j.module.domain.Seed4JEngineFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.qos.logback.classic.Level;
import com.seed4j.Logs;
import com.seed4j.LogsSpy;
import com.seed4j.LogsSpyExtension;
import com.seed4j.TestFileUtils;
import com.seed4j.UnitTest;
import com.seed4j.api.GeneratedProjectRepository;
import com.seed4j.api.Seed4JProjectFilePath;
import com.seed4j.api.file.TemplateRenderer;
import com.seed4j.api.properties.Seed4JProjectFolder;
import com.seed4j.api.replacement.MandatoryReplacementException;
import com.seed4j.api.replacement.Seed4JModuleMandatoryReplacementsFactory;
import com.seed4j.api.replacement.Seed4JModuleOptionalReplacementsFactory;
import com.seed4j.api.replacement.TextReplacer;
import com.seed4j.module.domain.replacement.ContentReplacers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@UnitTest
@ExtendWith(LogsSpyExtension.class)
class FileSystemReplacerTest {

  private static final FileSystemReplacer replacer = new FileSystemReplacer(TemplateRenderer.NOOP);

  @Logs
  private LogsSpy logs;

  @Test
  void shouldHandleMandatoryReplacementError() {
    String path = TestFileUtils.tmpDirForTest();

    assertThatThrownBy(() ->
      replacer.handle(
        new Seed4JProjectFolder(path),
        new ContentReplacers(
          Seed4JModuleMandatoryReplacementsFactory.builder(emptyModuleBuilder())
            .in(new Seed4JProjectFilePath("unknown"))
            .add(new TextReplacer(always(), "old"), "new")
            .and()
            .build()
            .replacers()
            .toList()
        ),
        emptyModuleContext()
      )
    ).isExactlyInstanceOf(MandatoryReplacementException.class);
  }

  @Test
  void shouldHandleOptionalReplacementError() {
    String path = TestFileUtils.tmpDirForTest();

    assertThatCode(() ->
      replacer.handle(
        new Seed4JProjectFolder(path),
        new ContentReplacers(
          Seed4JModuleOptionalReplacementsFactory.builder(emptyModuleBuilder())
            .in(new Seed4JProjectFilePath("unknown"))
            .add(new TextReplacer(always(), "old"), "new")
            .and()
            .build()
            .buildReplacers(new Seed4JProjectFolder("dummy"), mock(GeneratedProjectRepository.class))
            .toList()
        ),
        emptyModuleContext()
      )
    ).doesNotThrowAnyException();

    logs.shouldHave(Level.DEBUG, "Can't apply optional replacement");
  }
}
