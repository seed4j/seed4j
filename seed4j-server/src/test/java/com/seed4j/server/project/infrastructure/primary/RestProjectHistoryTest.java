package com.seed4j.server.project.infrastructure.primary;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.server.JsonHelper;
import com.seed4j.server.UnitTest;
import com.seed4j.server.project.domain.ModuleSlug;
import com.seed4j.server.project.domain.history.ModuleParameters;
import com.seed4j.server.project.domain.history.ProjectHistory;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

@UnitTest
class RestProjectHistoryTest {

  @Test
  void shouldSerializeToJson() {
    assertThat(JsonHelper.writeAsString(RestProjectHistory.from(projectHistory()))).isEqualTo(json());
  }

  private static ProjectHistory projectHistory() {
    return new ProjectHistory(List.of(new ModuleSlug("test-module")), new ModuleParameters(Map.of("key", "value")));
  }

  private String json() {
    return """
    {"modules":\
    [\
    {"slug":"test-module"}\
    ],\
    "properties":{"key":"value"}\
    }\
    """;
  }
}
