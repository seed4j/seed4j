package com.seed4j.module.infrastructure.secondary.source;

import static com.seed4j.module.infrastructure.secondary.source.SourceFolders.sourceWith;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ch.qos.logback.classic.Level;
import com.seed4j.Logs;
import com.seed4j.LogsSpy;
import com.seed4j.LogsSpyExtension;
import com.seed4j.UnitTest;
import com.seed4j.module.domain.ProjectFiles;
import com.seed4j.module.domain.source.Seed4JModuleSourceId;
import com.seed4j.module.infrastructure.secondary.FileSystemProjectFiles;
import com.seed4j.shared.error.domain.GeneratorException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
@ExtendWith(LogsSpyExtension.class)
class SourcedProjectFilesTest {

  private static final ProjectFiles HOST = new FileSystemProjectFiles();

  @Logs
  private LogsSpy logs;

  @Test
  void shouldReadFromHostClasspathWhenNoSourceContainsFile(@TempDir Path core) {
    ProjectFiles files = sources(sourceWith(core)).files(Seed4JModuleSourceId.UNKNOWN, HOST);

    assertThat(files.readString("/generator/module/nullmarked/package-info.java.mustache")).contains(
      "@org.jspecify.annotations.NullMarked"
    );
  }

  @Test
  void shouldReadFromOwnSourceFirst(@TempDir Path core, @TempDir Path extension) {
    Seed4JModuleSource coreSource = sourceWith(core, "/generator/a.txt", "core");
    Seed4JModuleSource extensionSource = sourceWith(extension, "/generator/a.txt", "extension");

    ProjectFiles files = sources(coreSource, extensionSource).files(extensionSource.id(), HOST);

    assertThat(files.readString("/generator/a.txt")).isEqualTo("extension");
    assertThat(new String(files.readBytes("/generator/a.txt"), UTF_8)).isEqualTo("extension");
  }

  @Test
  void shouldReadFromOtherSourceWhenMissingInOwn(@TempDir Path core, @TempDir Path extension) {
    Seed4JModuleSource coreSource = sourceWith(core, "/generator/a.txt", "core");
    Seed4JModuleSource extensionSource = sourceWith(extension);

    ProjectFiles files = sources(coreSource, extensionSource).files(extensionSource.id(), HOST);

    assertThat(files.readString("/generator/a.txt")).isEqualTo("core");
    logs.shouldNotHave(Level.WARN, "/generator/a.txt");
  }

  @Test
  void shouldWarnWhenSeveralOtherSourcesContainFile(@TempDir Path core, @TempDir Path other, @TempDir Path extension) {
    Seed4JModuleSource coreSource = sourceWith(core, "/generator/a.txt", "core");
    Seed4JModuleSource otherSource = sourceWith(other, "/generator/a.txt", "other");
    Seed4JModuleSource extensionSource = sourceWith(extension);

    ProjectFiles files = sources(coreSource, otherSource, extensionSource).files(extensionSource.id(), HOST);

    assertThat(files.readString("/generator/a.txt")).isEqualTo("core");
    logs.shouldHave(Level.WARN, "/generator/a.txt", 1);
  }

  @Test
  void shouldNotWarnWhenOwnSourceContainsFile(@TempDir Path core, @TempDir Path other, @TempDir Path extension) {
    Seed4JModuleSource coreSource = sourceWith(core, "/generator/a.txt", "core");
    Seed4JModuleSource otherSource = sourceWith(other, "/generator/a.txt", "other");
    Seed4JModuleSource extensionSource = sourceWith(extension, "/generator/a.txt", "extension");

    ProjectFiles files = sources(coreSource, otherSource, extensionSource).files(extensionSource.id(), HOST);

    assertThat(files.readString("/generator/a.txt")).isEqualTo("extension");
    logs.shouldNotHave(Level.WARN, "/generator/a.txt");
  }

  @Test
  void shouldFailOnUnknownFile(@TempDir Path core) {
    ProjectFiles files = sources(sourceWith(core)).files(Seed4JModuleSourceId.UNKNOWN, HOST);

    assertThatThrownBy(() -> files.readString("/generator/missing.txt"))
      .isInstanceOf(GeneratorException.class)
      .hasMessage("Can't find file: /generator/missing.txt");
  }

  @Test
  void shouldNotFindRecursivelyInSources(@TempDir Path core) {
    ProjectFiles files = sources(sourceWith(core)).files(Seed4JModuleSourceId.UNKNOWN, HOST);

    assertThatThrownBy(() -> files.findRecursivelyInPath("/generator")).isInstanceOf(UnsupportedOperationException.class);
  }

  private static Seed4JModuleSources sources(Seed4JModuleSource... sources) {
    return Seed4JModuleSources.of(List.of(sources).stream().map(SourceFolders::content).toList());
  }
}
