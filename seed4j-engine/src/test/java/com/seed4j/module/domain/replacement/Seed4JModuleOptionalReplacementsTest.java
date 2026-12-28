package com.seed4j.module.domain.replacement;

import static com.seed4j.api.Seed4JModule.*;
import static com.seed4j.api.replacement.ReplacementCondition.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.seed4j.UnitTest;
import com.seed4j.api.GeneratedProjectRepository;
import com.seed4j.api.properties.Seed4JProjectFolder;
import com.seed4j.api.replacement.Seed4JModuleOptionalReplacementsFactory;
import com.seed4j.api.replacement.TextReplacer;
import com.seed4j.module.domain.Seed4JModulesFixture;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

@UnitTest
class Seed4JModuleOptionalReplacementsTest {

  @Test
  void shouldSilentlyNotApplyReplacementOnUnknownCurrentValue() {
    assertThatCode(() -> replaceIn("src/test/resources/projects/maven/pom.xml")).doesNotThrowAnyException();
  }

  private static String replaceIn(String file) {
    Seed4JProjectFolder folder = new Seed4JProjectFolder("src/test/resources/projects");
    Seed4JModuleBuilder module = moduleBuilder(Seed4JModulesFixture.propertiesBuilder(folder.get()).build());

    return Seed4JModuleOptionalReplacementsFactory.builder(module)
      .in(path(file))
      .add(new TextReplacer(always(), "old"), "new")
      .and()
      .build()
      .buildReplacers(new Seed4JProjectFolder("dummy"), mock(GeneratedProjectRepository.class))
      .reduce(readContent(file), (content, replacer) -> replacer.apply(content), (first, second) -> first);
  }

  private static String readContent(String file) {
    try {
      return Files.readString(Path.of(file));
    } catch (IOException _) {
      throw new AssertionError();
    }
  }
}
