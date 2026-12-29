package com.seed4j.api.nodejs;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class NodePackagesVersionSourceTest {

  @Test
  void shouldBeItsOwnFactory() {
    NodePackagesVersionSourceFactory factory = NodePackagesVersionSource.COMMON;

    assertThat(factory.build()).isEqualTo(NodePackagesVersionSource.COMMON);
  }
}
