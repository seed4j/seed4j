package com.seed4j.module.domain.nodejs;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class NodeVersionsTest {

  private static final NodePackagesVersionSource VUE = new NodePackagesVersionSource("vue");

  @Test
  void shouldGetVersionFromSourceFactory() {
    NodePackagesVersions versions = NodePackagesVersions.builder()
      .put(VUE, List.of(new NodePackage(new NodePackageName("vue"), new NodePackageVersion("3.5.0"))))
      .build();
    NodeVersions nodeVersions = () -> versions;

    assertThat(nodeVersions.get("vue", () -> VUE)).isEqualTo(new NodePackageVersion("3.5.0"));
  }
}
