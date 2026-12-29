package com.seed4j.engine.shared;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * The JSON mapper of the engine files (history, presets): absent values are not written, as the files written by Seed4J
 * 2.x.
 */
public final class EngineJson {

  private EngineJson() {}

  public static ObjectMapper mapper() {
    return JsonMapper.builder()
      .changeDefaultPropertyInclusion(inclusion ->
        inclusion.withValueInclusion(Include.NON_ABSENT).withContentInclusion(Include.NON_ABSENT)
      )
      .build();
  }
}
