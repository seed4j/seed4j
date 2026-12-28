package com.seed4j.module.infrastructure.secondary.source;

import static com.seed4j.module.infrastructure.secondary.source.SourceFolders.content;
import static com.seed4j.module.infrastructure.secondary.source.SourceFolders.sourceWith;
import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import com.seed4j.engine.TestModuleResourceProvider;
import com.seed4j.module.domain.source.Seed4JModuleSourceId;
import com.seed4j.module.infrastructure.secondary.TestDependenciesVersions;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class Seed4JModuleSourcesTest {

  @Test
  void shouldGroupProvidersOfClasspathFoldersInOneSource() {
    Seed4JModuleSources sources = Seed4JModuleSources.load(getClass().getClassLoader());

    assertThat(sources.all())
      .filteredOn(content -> content.source().id().equals(new Seed4JModuleSourceId("folders")))
      .singleElement()
      .satisfies(content -> {
        assertThat(content.modules()).hasAtLeastOneElementOfType(TestModuleResourceProvider.class);
        assertThat(content.versions()).singleElement().isInstanceOf(TestDependenciesVersions.class);
      });
  }

  @Test
  void shouldPrioritizeOwnSource(@TempDir Path a, @TempDir Path b, @TempDir Path c) {
    Seed4JModuleSource sourceA = sourceWith(a);
    Seed4JModuleSource sourceB = sourceWith(b);
    Seed4JModuleSource sourceC = sourceWith(c);
    Seed4JModuleSources sources = Seed4JModuleSources.of(List.of(content(sourceA), content(sourceB), content(sourceC)));

    assertThat(sources.prioritized(sourceB.id())).containsExactly(sourceB, sourceA, sourceC);
    assertThat(sources.prioritized(Seed4JModuleSourceId.UNKNOWN)).containsExactly(sourceA, sourceB, sourceC);
  }

  @Test
  void shouldGiveFirstDiscoveredSource(@TempDir Path a, @TempDir Path b) {
    Seed4JModuleSource sourceA = sourceWith(a);
    Seed4JModuleSources sources = Seed4JModuleSources.of(List.of(content(sourceA), content(sourceWith(b))));

    assertThat(sources.first()).isEqualTo(sourceA.id());
  }

  @Test
  void shouldGiveUnknownFirstSourceWithoutSource() {
    assertThat(Seed4JModuleSources.of(List.of()).first()).isEqualTo(Seed4JModuleSourceId.UNKNOWN);
  }
}
