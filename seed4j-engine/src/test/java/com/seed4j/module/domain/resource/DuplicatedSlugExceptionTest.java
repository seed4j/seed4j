package com.seed4j.module.domain.resource;

import static org.assertj.core.api.Assertions.*;

import com.seed4j.UnitTest;
import com.seed4j.module.domain.Seed4JModuleSlug;
import com.seed4j.module.domain.source.Seed4JModuleSourceId;
import com.seed4j.shared.error.domain.ErrorStatus;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class DuplicatedSlugExceptionTest {

  @Test
  void shouldGetExceptionInformation() {
    DuplicatedSlugException exception = new DuplicatedSlugException(
      new Seed4JModuleSlug("dummy"),
      List.of(new Seed4JModuleSourceId("core"), new Seed4JModuleSourceId("extension"))
    );

    assertThat(exception.getMessage()).isEqualTo(
      "Module dummy is provided by several sources (core, extension), ensure that slugs are unique"
    );
    assertThat(exception.key()).isEqualTo(ResourceErrorKey.DUPLICATED_SLUG);
    assertThat(exception.status()).isEqualTo(ErrorStatus.INTERNAL_SERVER_ERROR);
  }

  @Test
  void shouldNameSourceOnceForDuplicateInsideSource() {
    DuplicatedSlugException exception = new DuplicatedSlugException(
      new Seed4JModuleSlug("dummy"),
      List.of(Seed4JModuleSourceId.UNKNOWN, Seed4JModuleSourceId.UNKNOWN)
    );

    assertThat(exception.getMessage()).isEqualTo("Module dummy is provided several times by source unknown, ensure that slugs are unique");
  }
}
