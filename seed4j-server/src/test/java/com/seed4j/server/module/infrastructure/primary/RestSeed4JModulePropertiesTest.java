package com.seed4j.server.module.infrastructure.primary;

import static com.seed4j.engine.apply.Seed4JEngineFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.server.JsonHelper;
import com.seed4j.server.UnitTest;
import com.seed4j.server.shared.projectfolder.domain.ProjectFolder;
import org.junit.jupiter.api.Test;

@UnitTest
class RestSeed4JModulePropertiesTest {

  private static final ProjectFolder projectFolder = mock(ProjectFolder.class);

  @Test
  void shouldNotConvertToPropertiesWithInvalidProjectFolder() {
    when(projectFolder.isInvalid("/test")).thenReturn(true);

    assertThatThrownBy(() -> JsonHelper.readFromJson(json(), RestSeed4JModuleProperties.class).toDomain(projectFolder)).isExactlyInstanceOf(
      InvalidProjectFolderException.class
    );
  }

  @Test
  void shouldConvertToProperties() {
    assertThat(JsonHelper.readFromJson(json(), RestSeed4JModuleProperties.class).toDomain(projectFolder))
      .usingRecursiveComparison()
      .isEqualTo(allProperties());
  }

  @Test
  void shouldConvertToPropertiesWithoutParameters() {
    Seed4JModuleProperties properties = JsonHelper.readFromJson(
      """
      {
        "projectFolder": "/test"
      }
      """,
      RestSeed4JModuleProperties.class
    ).toDomain(projectFolder);

    assertThat(properties.getParameters()).isEmpty();
  }

  private static String json() {
    return """
    {
      "projectFolder": "/test",
      "commit": true,
      "parameters": {
        "packageName": "com.seed4j.growth",
        "indentSize": 2,
        "projectName": "Seed4J project",
        "baseName": "seed4j",
        "optionalString": "optional",
        "mandatoryInteger": 42,
        "mandatoryBoolean": true,
        "optionalBoolean": true
      }
    }
      """;
  }
}
