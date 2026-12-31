package com.seed4j.engine.history;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.seed4j.engine.source.Seed4JModuleSourceId;
import java.time.Instant;
import java.util.Map;
import org.jspecify.annotations.Nullable;

final class PersistedProjectAction {

  private final String module;
  private final Instant date;
  private final @Nullable String source;
  private final Map<String, Object> properties;

  private PersistedProjectAction(
    @JsonProperty("module") String module,
    @JsonProperty("date") Instant date,
    @JsonProperty("source") @Nullable String source,
    @JsonProperty("properties") Map<String, Object> properties
  ) {
    this.module = module;
    this.date = date;
    this.source = source;
    this.properties = properties;
  }

  static PersistedProjectAction from(ProjectAction action) {
    return new PersistedProjectAction(action.module().get(), action.date(), persistedSource(action.source()), action.parameters().get());
  }

  // an unknown source is not written: the action file stays as it was before the sources were recorded
  private static @Nullable String persistedSource(Seed4JModuleSourceId source) {
    if (Seed4JModuleSourceId.UNKNOWN.equals(source)) {
      return null;
    }

    return source.value();
  }

  ProjectAction toDomain() {
    return ProjectAction.builder()
      .module(getModule())
      .date(getDate())
      .source(source == null ? Seed4JModuleSourceId.UNKNOWN : new Seed4JModuleSourceId(source))
      .parameters(getProperties());
  }

  public String getModule() {
    return module;
  }

  public Instant getDate() {
    return date;
  }

  public @Nullable String getSource() {
    return source;
  }

  public Map<String, Object> getProperties() {
    return properties;
  }
}
