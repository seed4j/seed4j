package com.seed4j.engine.history;

import com.seed4j.api.properties.Seed4JProjectFolder;
import com.seed4j.engine.source.Seed4JModuleSourceId;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class ProjectHistoryFixture {

  private ProjectHistoryFixture() {}

  public static ProjectHistory projectHistory() {
    return new ProjectHistory(List.of(projectAction()));
  }

  public static Seed4JProjectFolder projectFolder() {
    return new Seed4JProjectFolder("/tmp/test-project");
  }

  public static ProjectAction projectAction() {
    return ProjectAction.builder()
      .module("test-module")
      .date(Instant.parse("2021-12-03T10:15:30.00Z"))
      .source(Seed4JModuleSourceId.UNKNOWN)
      .parameters(Map.of("key", "value"));
  }

  public static ProjectAction firstProjectAction() {
    return ProjectAction.builder()
      .module("another-test-module")
      .date(Instant.parse("2025-12-03T10:15:30Z"))
      .source(Seed4JModuleSourceId.UNKNOWN)
      .parameters(Map.of("key", "first-value"));
  }

  public static ProjectAction secondProjectAction() {
    return ProjectAction.builder()
      .module("another-test-module")
      .date(Instant.parse("2025-12-03T10:15:31Z"))
      .source(Seed4JModuleSourceId.UNKNOWN)
      .parameters(Map.of("key", "second-value"));
  }
}
