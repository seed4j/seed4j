package com.seed4j.modules.server.springboot.common.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.modules.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class SpringBootPropertiesTest {

  @Test
  void shouldWriteMainPropertiesInConfigFolderFirst() {
    assertThat(SpringBootProperties.SPRING_MAIN.folders()).containsExactly("src/main/resources/config/", "src/main/resources/");
    assertThat(SpringBootProperties.SPRING_MAIN.filename()).isEqualTo("application");
  }

  @Test
  void shouldWriteTestPropertiesWithTestProfile() {
    assertThat(SpringBootProperties.SPRING_TEST.folders()).containsExactly("src/test/resources/config/", "src/test/resources/");
    assertThat(SpringBootProperties.SPRING_TEST.filename()).isEqualTo("application-test");
  }
}
