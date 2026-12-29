package com.seed4j.server.module.infrastructure.primary;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.engine.catalog.Seed4JModuleSlugs;
import com.seed4j.engine.preset.Preset;
import com.seed4j.engine.preset.PresetName;
import com.seed4j.engine.preset.Presets;
import com.seed4j.server.JsonHelper;
import com.seed4j.server.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class RestPresetsTest {

  @Test
  void shouldSerializeToJson() {
    assertThat(JsonHelper.writeAsString(RestPresets.from(presets()))).isEqualTo(json());
  }

  private static Presets presets() {
    return new Presets(
      List.of(
        new Preset(
          new PresetName("test preset one"),
          new Seed4JModuleSlugs(List.of(new Seed4JModuleSlug("test-module-one"), new Seed4JModuleSlug("test-module-two")))
        ),
        new Preset(
          new PresetName("test preset two"),
          new Seed4JModuleSlugs(List.of(new Seed4JModuleSlug("test-module-three"), new Seed4JModuleSlug("test-module-four")))
        )
      )
    );
  }

  private static String json() {
    return """
    {\
    "presets":[\
    {\
    "name":"test preset one",\
    "modules":[\
    {"slug":"test-module-one"},\
    {"slug":"test-module-two"}\
    ]\
    },\
    {\
    "name":"test preset two",\
    "modules":[\
    {"slug":"test-module-three"},\
    {"slug":"test-module-four"}\
    ]\
    }\
    ]\
    }\
    """;
  }
}
