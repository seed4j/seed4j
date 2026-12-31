package com.seed4j.engine.history;

import static com.seed4j.engine.apply.Seed4JModulesFixture.propertiesBuilder;
import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.JsonHelper;
import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.properties.Seed4JProjectFolder;
import com.seed4j.engine.Seed4JModuleApplied;
import com.seed4j.engine.source.Seed4JModuleSourceId;
import java.nio.file.Path;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class ProjectHistoriesTest {

  private static final Instant FIRST_DATE = Instant.parse("2026-12-29T10:15:30Z");
  private static final Seed4JModuleSourceId EXTENSION = new Seed4JModuleSourceId("com.example:ext:1.0.0");
  private static final Instant SECOND_DATE = Instant.parse("2026-12-29T10:16:30Z");

  private final FileSystemProjectHistoryRepository repository = new FileSystemProjectHistoryRepository(JsonHelper.jsonMapper());
  private final ProjectHistories histories = new ProjectHistories(repository);

  @Test
  void shouldAppendModuleApplied(@TempDir Path project) {
    histories.append(applied(project, "init", FIRST_DATE, "baseName", "first"));

    ProjectHistory history = repository.get(new Seed4JProjectFolder(project.toString()));

    assertThat(history.actions())
      .singleElement()
      .satisfies(action -> {
        assertThat(action.module()).isEqualTo(new Seed4JModuleSlug("init"));
        assertThat(action.date()).isEqualTo(FIRST_DATE);
        assertThat(action.parameters().get()).containsEntry("baseName", "first");
      });
  }

  @Test
  void shouldRecordSourceOfAppliedModule(@TempDir Path project) {
    histories.append(
      new Seed4JModuleApplied(new Seed4JModuleSlug("init"), EXTENSION, propertiesBuilder(project.toString()).build(), FIRST_DATE)
    );

    ProjectHistory history = repository.get(new Seed4JProjectFolder(project.toString()));

    assertThat(history.actions()).singleElement().extracting(ProjectAction::source).isEqualTo(EXTENSION);
  }

  @Test
  void shouldSummarizeHistory(@TempDir Path project) {
    histories.append(applied(project, "init", FIRST_DATE, "baseName", "first"));
    histories.append(applied(project, "maven-java", SECOND_DATE, "baseName", "second"));

    ProjectHistorySummary summary = histories.summary(new Seed4JProjectFolder(project.toString()));

    assertThat(summary.modules()).containsExactly("init", "maven-java");
    assertThat(summary.properties()).containsEntry("baseName", "second");
  }

  private static Seed4JModuleApplied applied(Path project, String slug, Instant date, String key, String value) {
    return new Seed4JModuleApplied(
      new Seed4JModuleSlug(slug),
      EXTENSION,
      propertiesBuilder(project.toString()).put(key, value).build(),
      date
    );
  }
}
