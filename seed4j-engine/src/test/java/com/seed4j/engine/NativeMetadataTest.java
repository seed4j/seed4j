package com.seed4j.engine;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@UnitTest
class NativeMetadataTest {

  private static final String METADATA = "/META-INF/native-image/com.seed4j/seed4j-engine/reachability-metadata.json";

  @Test
  void shouldDeclareExistingTypes() throws IOException {
    JsonNode reflection = metadata().get("reflection");

    assertThat(reflection.values())
      .isNotEmpty()
      .allSatisfy(entry -> assertThat(type(entry.get("type").asString())).isNotNull());
  }

  @Test
  void shouldDeclareTemplatesPresetsAndJGitMessages() throws IOException {
    JsonNode metadata = metadata();

    assertThat(metadata.get("resources").values())
      .extracting(resource -> resource.get("glob").asString())
      .contains("generator/**", "presets", "presets/**");
    assertThat(metadata.get("bundles").values())
      .extracting(bundle -> bundle.get("name").asString())
      .contains("org.eclipse.jgit.internal.JGitText");
  }

  private static JsonNode metadata() throws IOException {
    try (InputStream input = NativeMetadataTest.class.getResourceAsStream(METADATA)) {
      assertThat(input).as(METADATA).isNotNull();

      return JsonMapper.builder().build().readTree(input);
    }
  }

  private static Class<?> type(String name) {
    try {
      return Class.forName(name);
    } catch (ClassNotFoundException e) {
      throw new AssertionError("Unknown type in native metadata: " + name, e);
    }
  }
}
