package com.seed4j.engine;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import com.seed4j.api.properties.Seed4JProjectFolder;
import com.seed4j.history.domain.ProjectAction;
import com.seed4j.history.domain.ProjectHistory;
import com.seed4j.history.infrastructure.secondary.FileSystemProjectHistoryRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class EngineJsonTest {

  @Test
  void shouldWriteHistoryWithoutAbsentValues() {
    Map<String, @Nullable Object> properties = new HashMap<>();
    properties.put("kept", "value");
    properties.put("missing", null);

    String json = EngineJson.mapper().writeValueAsString(new Sample("value", null, Optional.empty(), properties));

    assertThat(json).isEqualTo("{\"present\":\"value\",\"properties\":{\"kept\":\"value\"}}");
  }

  @Test
  void shouldReadExistingHistoryFile(@TempDir Path project) throws IOException {
    Path modules = Files.createDirectories(project.resolve(".seed4j/modules"));
    Files.copy(Path.of("src/test/resources/engine-history/20261228103615926-init.json"), modules.resolve("20261228103615926-init.json"));

    ProjectHistory history = new FileSystemProjectHistoryRepository(EngineJson.mapper()).get(new Seed4JProjectFolder(project.toString()));

    assertThat(history.actions())
      .singleElement()
      .extracting(ProjectAction::module)
      .extracting(module -> module.get())
      .isEqualTo("init");
    assertThat(history.latestProperties().get()).containsEntry("baseName", "seed4jextension").containsEntry("serverPort", 8081);
  }

  private record Sample(String present, @Nullable String missing, Optional<String> empty, Map<String, @Nullable Object> properties) {}
}
