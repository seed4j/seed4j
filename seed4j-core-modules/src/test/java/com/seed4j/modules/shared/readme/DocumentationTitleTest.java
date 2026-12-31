package com.seed4j.modules.shared.readme;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.modules.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class DocumentationTitleTest {

  @Test
  void shouldCleanFilename() {
    assertThat(new DocumentationTitle("Special chars & $ éè").filename()).isEqualTo("special-chars-ee");
  }
}
