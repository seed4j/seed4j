package com.seed4j.engine.history;

import static com.seed4j.engine.history.ProjectHistoryFixture.firstProjectAction;
import static com.seed4j.engine.history.ProjectHistoryFixture.projectAction;
import static com.seed4j.engine.history.ProjectHistoryFixture.projectFolder;
import static com.seed4j.engine.history.ProjectHistoryFixture.secondProjectAction;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.seed4j.JsonHelper;
import com.seed4j.TestFileUtils;
import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.GeneratorException;
import com.seed4j.api.properties.Seed4JProjectFolder;
import com.seed4j.engine.source.Seed4JModuleSourceId;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectWriter;

@UnitTest
class FileSystemProjectHistoryRepositoryTest {

  private static final FileSystemProjectHistoryRepository histories = new FileSystemProjectHistoryRepository(JsonHelper.jsonMapper());

  @Nested
  @DisplayName("Save history")
  class FileSystemProjectHistoryRepositorySaveTest {

    @Test
    void shouldHandleSerializationError() throws JacksonException {
      ObjectWriter writer = mock(ObjectWriter.class);
      when(writer.writeValueAsBytes(any())).thenThrow(JacksonException.class);

      ObjectMapper json = mock(ObjectMapper.class);
      when(json.writerWithDefaultPrettyPrinter()).thenReturn(writer);

      FileSystemProjectHistoryRepository repository = new FileSystemProjectHistoryRepository(json);

      assertThatThrownBy(() -> repository.save(projectFolder(), projectAction())).isExactlyInstanceOf(GeneratorException.class);
    }

    @Test
    void shouldSaveHistory() throws IOException {
      Seed4JProjectFolder path = folder().build();

      histories.save(path, projectAction());

      try (Stream<Path> files = Files.list(Path.of(path.get(), ".seed4j/modules"))) {
        Path filepath = files.findFirst().orElseThrow();
        assertThat(filepath.getFileName().toString()).startsWith("20").endsWith("-test-module.json");
        assertThat(Files.readString(filepath)).isEqualToIgnoringWhitespace(
          """
          {
            "module" : "test-module",
            "date" : "2021-12-03T10:15:30Z",
            "properties" : {
              "key" : "value"
            }
          }
          """
        );
      }
    }

    @Test
    void shouldWriteActionSource() throws IOException {
      Seed4JProjectFolder path = folder().build();

      histories.save(
        path,
        ProjectAction.builder()
          .module("test-module")
          .date(Instant.parse("2021-12-03T10:15:30Z"))
          .source(new Seed4JModuleSourceId("com.example:ext:1.0.0"))
          .parameters(Map.of())
      );

      try (Stream<Path> files = Files.list(Path.of(path.get(), ".seed4j/modules"))) {
        assertThat(Files.readString(files.findFirst().orElseThrow())).contains("\"source\" : \"com.example:ext:1.0.0\"");
      }
    }

    @Test
    void shouldSaveHistoryInSeed4JFolderOfAProjectWithLegacyJHipsterHistory() throws IOException {
      Seed4JProjectFolder path = folder().add("src/test/resources/projects/history/history.json", ".jhipster/modules/history.json").build();

      histories.save(path, projectAction());

      try (Stream<Path> legacyFiles = Files.list(Path.of(path.get(), ".jhipster/modules"))) {
        assertThat(legacyFiles).containsExactly(Path.of(path.get(), ".jhipster/modules/history.json"));
      }
      assertThat(histories.get(path).actions()).hasSize(2);
    }
  }

  @Nested
  @DisplayName("Get history")
  class FileSystemProjectHistoryRepositoryGetTest {

    @Test
    void shouldHandleDeserializationErrors() {
      Seed4JProjectFolder path = folder().add("src/test/resources/projects/history/history.json", ".seed4j/modules/history.json").build();
      ObjectMapper json = mock(ObjectMapper.class);
      when(json.readValue(any(byte[].class), eq(PersistedProjectHistory.class))).thenThrow(JacksonException.class);

      FileSystemProjectHistoryRepository repository = new FileSystemProjectHistoryRepository(json);

      assertThatThrownBy(() -> repository.get(path)).isExactlyInstanceOf(GeneratorException.class);
    }

    @Test
    void shouldGetEmptyHistoryFromUnknownFiles() {
      Seed4JProjectFolder path = folder().build();

      ProjectHistory history = histories.get(path);

      assertThat(history.actions()).isEmpty();
    }

    @Test
    void shouldReadActionWithoutSourceAsUnknown() {
      Seed4JProjectFolder path = folder()
        .add("src/test/resources/engine-history/20261228103615926-init.json", ".seed4j/modules/20261228103615926-init.json")
        .build();

      ProjectHistory history = histories.get(path);

      assertThat(history.actions())
        .singleElement()
        .satisfies(action -> {
          assertThat(action.source()).isEqualTo(Seed4JModuleSourceId.UNKNOWN);
          assertThat(action.module()).isEqualTo(new Seed4JModuleSlug("init"));
          assertThat(action.parameters().get()).containsEntry("projectName", "Growth Project");
        });
    }

    @Test
    void shouldGetExistingHistory() {
      Seed4JProjectFolder path = folder().add("src/test/resources/projects/history/history.json", ".seed4j/modules/history.json").build();

      ProjectHistory history = histories.get(path);

      assertThat(history.actions()).usingRecursiveFieldByFieldElementComparator().containsExactly(projectAction());
    }

    @Test
    void shouldGetExistingHistoryFromOneActionFiles() {
      Seed4JProjectFolder path = folder()
        .add(
          "src/test/resources/projects/composed-history/20250819203000-another-test-module.json",
          ".seed4j/modules/20250819203000-another-test-module.json"
        )
        .build();

      ProjectHistory history = histories.get(path);

      assertThat(history.actions()).usingRecursiveFieldByFieldElementComparator().containsExactly(firstProjectAction());
    }

    @Test
    void shouldGetExistingHistoryFromMultipleFiles() {
      Seed4JProjectFolder path = folder()
        .add("src/test/resources/projects/composed-history/history.json", ".seed4j/modules/history.json")
        .add(
          "src/test/resources/projects/composed-history/20250819203000-another-test-module.json",
          ".seed4j/modules/20250819203000-another-test-module.json"
        )
        .add(
          "src/test/resources/projects/composed-history/20250819203001002-another-test-module.json",
          ".seed4j/modules/20250819203001002-another-test-module.json"
        )
        .add("src/test/resources/projects/composed-history/dummy.txt", ".seed4j/modules/dummy.txt")
        .build();

      ProjectHistory history = histories.get(path);

      assertThat(history.actions())
        .usingRecursiveFieldByFieldElementComparator()
        .containsExactly(projectAction(), firstProjectAction(), secondProjectAction());
    }

    @Test
    void shouldNotLeakActionFilesOfAProjectIntoTheHistoryOfAnotherProject() {
      Seed4JProjectFolder projectWithActionFile = folder()
        .add(
          "src/test/resources/projects/composed-history/20250819203000-another-test-module.json",
          ".seed4j/modules/20250819203000-another-test-module.json"
        )
        .build();
      histories.get(projectWithActionFile);

      ProjectHistory history = histories.get(folder().build());

      assertThat(history.actions()).isEmpty();
    }

    @Test
    void shouldGetExistingHistoryFromLegacyJHipsterFolder() {
      Seed4JProjectFolder path = folder()
        .add("src/test/resources/projects/composed-history/history.json", ".jhipster/modules/history.json")
        .add(
          "src/test/resources/projects/composed-history/20250819203000-another-test-module.json",
          ".jhipster/modules/20250819203000-another-test-module.json"
        )
        .build();

      ProjectHistory history = histories.get(path);

      assertThat(history.actions()).usingRecursiveFieldByFieldElementComparator().containsExactly(projectAction(), firstProjectAction());
    }

    @Test
    void shouldGetLegacyJHipsterHistoryBeforeSeed4JHistory() {
      Seed4JProjectFolder path = folder()
        .add("src/test/resources/projects/composed-history/history.json", ".jhipster/modules/history.json")
        .add(
          "src/test/resources/projects/composed-history/20250819203000-another-test-module.json",
          ".seed4j/modules/20250819203000-another-test-module.json"
        )
        .build();

      ProjectHistory history = histories.get(path);

      assertThat(history.actions()).usingRecursiveFieldByFieldElementComparator().containsExactly(projectAction(), firstProjectAction());
    }
  }

  private static FolderBuilder folder() {
    return new FolderBuilder();
  }

  private static final class FolderBuilder {

    private final Path folder;

    private FolderBuilder() {
      folder = Path.of(TestFileUtils.tmpDirForTest());

      createFolder();
    }

    private void createFolder() throws AssertionError {
      try {
        Files.createDirectories(folder);
      } catch (IOException e) {
        throw new AssertionError(e);
      }
    }

    private FolderBuilder add(String source, String destination) {
      Path sourcePath = Path.of(source);

      try {
        Path destinationPath = folder.resolve(destination);
        Files.createDirectories(destinationPath.getParent());
        Files.copy(sourcePath, destinationPath);
      } catch (IOException e) {
        throw new AssertionError(e);
      }

      return this;
    }

    private Seed4JProjectFolder build() {
      return new Seed4JProjectFolder(folder.toString());
    }
  }
}
