package com.seed4j.engine.sourcesresolution;

import static com.seed4j.engine.sourcesresolution.TestRepository.dependencies;
import static com.seed4j.engine.sourcesresolution.TestRepository.dependency;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.engine.Seed4JDeclaredSource;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourceVersions.MavenSourceVersions;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class MimaSourcesVersionsReaderTest {

  private static final Seed4JApiVersion HOST = Seed4JApiVersion.parse("3.1.0");

  @TempDir
  private Path folder;

  @Test
  void shouldFindNewerCompatibleVersion() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.0.0", "3.1.0");
    publish(repository, "1.1.0", "3.1.0");

    MavenSourceVersions versions = versions(repository, "1.0.0");

    assertThat(versions.latest()).isEqualTo("1.1.0");
    assertThat(versions.latestCompatible()).isEqualTo("1.1.0");
    assertThat(versions.outdated()).isTrue();
    assertThat(versions.newerIncompatible()).isFalse();
  }

  @Test
  void shouldNotProposeVersionNeedingNewerApi() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.1.0", "3.1.0");
    publish(repository, "1.2.0", "3.2.0");

    MavenSourceVersions versions = versions(repository, "1.0.0");

    assertThat(versions.latest()).isEqualTo("1.2.0");
    assertThat(versions.latestCompatible()).isEqualTo("1.1.0");
    assertThat(versions.newerIncompatible()).isTrue();
  }

  @Test
  void shouldBeUpToDate() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.0.0", "3.1.0");
    publish(repository, "1.1.0", "3.1.0");

    MavenSourceVersions versions = versions(repository, "1.1.0");

    assertThat(versions.latest()).isEqualTo("1.1.0");
    assertThat(versions.latestCompatible()).isEqualTo("1.1.0");
    assertThat(versions.outdated()).isFalse();
  }

  @Test
  void shouldIgnorePublishedSnapshots() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.1.0", "3.1.0");
    publish(repository, "1.3.0-SNAPSHOT", "3.1.0");

    assertThat(versions(repository, "1.0.0").latest()).isEqualTo("1.1.0");
  }

  @Test
  void shouldProposeReleaseOfDeclaredSnapshot() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.1.0", "3.1.0");

    assertThat(versions(repository, "1.1.0-SNAPSHOT").latestCompatible()).isEqualTo("1.1.0");
  }

  @Test
  void shouldSkipCandidateWithoutSeed4JApi() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.1.0", "3.1.0");
    repository.publish("com.example:ext:1.2.0", "");

    assertThat(versions(repository, "1.0.0").latestCompatible()).isEqualTo("1.1.0");
  }

  @Test
  void shouldSkipCandidateWithUnreadablePom() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.1.0", "3.1.0");
    repository.publish(
      "com.example:ext:1.2.0",
      """
      <parent>
        <groupId>com.example</groupId>
        <artifactId>missing-parent</artifactId>
        <version>1.0.0</version>
      </parent>
      """
    );

    assertThat(versions(repository, "1.0.0").latestCompatible()).isEqualTo("1.1.0");
  }

  @Test
  void shouldKeepDeclaredVersionWhenNothingIsPublished() {
    TestRepository repository = TestRepository.in(folder);

    MavenSourceVersions versions = new MimaSourcesVersionsReader(repository.resolution(), HOST)
      .versions(List.of(source("1.0.0")))
      .getFirst();

    assertThat(versions.latest()).isEqualTo("1.0.0");
    assertThat(versions.latestCompatible()).isEqualTo("1.0.0");
  }

  @Test
  void shouldSeeVersionPublishedAfterPreviousRead() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.1.0", "3.1.0");
    versions(repository, "1.0.0");
    publish(repository, "1.2.0", "3.1.0");

    assertThat(versions(repository, "1.0.0").latest()).isEqualTo("1.2.0");
  }

  @Test
  void shouldNotReadVersionsOfInvalidDeclaredVersion() {
    TestRepository repository = TestRepository.in(folder);

    assertThatThrownBy(() -> versions(repository, "1.0.0)"))
      .isExactlyInstanceOf(UnresolvableSourceException.class)
      .hasMessageContaining("com.example:ext:1.0.0)");
  }

  @Test
  void shouldSkipCandidateWithInvalidSeed4JApiVersion() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.1.0", "3.1.0");
    publish(repository, "1.2.0", "[3.0,4.0)");

    assertThat(versions(repository, "1.0.0").latestCompatible()).isEqualTo("1.1.0");
  }

  @Test
  void shouldNotReadVersionsFromUnreachableRepository() {
    TestRepository repository = TestRepository.in(folder);
    MimaSourcesVersionsReader reader = new MimaSourcesVersionsReader(
      repository.resolutionWithMirror("unreachable", "http://127.0.0.1:9/repository").offline(false),
      HOST
    );

    assertThatThrownBy(() -> reader.versions(List.of(source("1.0.0"))))
      .isExactlyInstanceOf(UnresolvableSourceException.class)
      .hasMessageContaining("http://127.0.0.1:9/repository");
  }

  @Test
  void shouldKeepDeclaredVersionWhenRepositoryDoesNotKnowSource() {
    TestRepository repository = TestRepository.in(folder);
    repository.publish("com.example:other:1.0.0", "");

    MavenSourceVersions versions = versions(repository, "1.0.0");

    assertThat(versions.latest()).isEqualTo("1.0.0");
    assertThat(versions.latestCompatible()).isEqualTo("1.0.0");
  }

  @Test
  void shouldNotProposePreReleaseForRelease() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.1.0", "3.1.0");
    publish(repository, "1.2.0-RC1", "3.1.0");
    publish(repository, "2.0.0.M1", "3.1.0");

    MavenSourceVersions versions = versions(repository, "1.0.0");

    assertThat(versions.latest()).isEqualTo("1.1.0");
    assertThat(versions.latestCompatible()).isEqualTo("1.1.0");
  }

  @Test
  void shouldProposePreReleaseForPreRelease() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "2.0.0-M2", "3.1.0");

    assertThat(versions(repository, "2.0.0-M1").latestCompatible()).isEqualTo("2.0.0-M2");
  }

  @Test
  void shouldGiveTheLatestCompatibleVersionOfAnAggregator() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.1.0", "3.1.0");
    publish(repository, "1.2.0", "4.0.0");
    publishAggregator(repository, "1.1.0", dependencies(dependency("com.example:ext:1.1.0", "compile")));
    publishAggregator(repository, "1.2.0", dependencies(dependency("com.example:ext:1.2.0", "compile")));

    MavenSourceVersions versions = aggregatorVersions(repository, "1.0.0");

    assertThat(versions.latest()).isEqualTo("1.2.0");
    assertThat(versions.latestCompatible()).isEqualTo("1.1.0");
  }

  @Test
  void shouldSkipAnAggregatorVersionWithoutSource() {
    TestRepository repository = TestRepository.in(folder);
    publishAggregator(repository, "1.1.0", "");

    assertThat(aggregatorVersions(repository, "1.0.0").latestCompatible()).isEqualTo("1.0.0");
  }

  @Test
  void shouldSkipAnAggregatorVersionInACycle() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.1.0", "3.1.0");
    repository.publish(
      "com.example:clients:1.1.0",
      "<packaging>pom</packaging>" + dependencies(dependency("com.example:all:1.1.0", "compile"))
    );
    publishAggregator(
      repository,
      "1.1.0",
      dependencies(dependency("com.example:ext:1.1.0", "compile"), dependency("com.example:clients:1.1.0", "compile"))
    );

    assertThat(aggregatorVersions(repository, "1.0.0").latestCompatible()).isEqualTo("1.0.0");
  }

  @Test
  void shouldCheckASourceSharedByTwoAggregators() {
    TestRepository repository = TestRepository.in(folder);
    publish(repository, "1.1.0", "3.1.0");
    repository.publish(
      "com.example:clients:1.1.0",
      "<packaging>pom</packaging>" + dependencies(dependency("com.example:ext:1.1.0", "compile"))
    );
    publishAggregator(
      repository,
      "1.1.0",
      dependencies(dependency("com.example:ext:1.1.0", "compile"), dependency("com.example:clients:1.1.0", "compile"))
    );

    assertThat(aggregatorVersions(repository, "1.0.0").latestCompatible()).isEqualTo("1.1.0");
  }

  private static void publishAggregator(TestRepository repository, String version, String pomContent) {
    repository.publish("com.example:all:" + version, "<packaging>pom</packaging>" + pomContent);
  }

  private static MavenSourceVersions aggregatorVersions(TestRepository repository, String declared) {
    return new MimaSourcesVersionsReader(repository.resolutionWithRemote(), HOST)
      .versions(List.of(Seed4JDeclaredSource.coordinate("com.example:all:" + declared)))
      .getFirst();
  }

  private static void publish(TestRepository repository, String version, String apiVersion) {
    repository.publish("com.example:ext:" + version, dependencies(dependency("com.seed4j:seed4j-api:" + apiVersion, "provided")));
  }

  private static MavenSourceVersions versions(TestRepository repository, String declared) {
    return new MimaSourcesVersionsReader(repository.resolutionWithRemote(), HOST).versions(List.of(source(declared))).getFirst();
  }

  private static MavenSource source(String version) {
    return Seed4JDeclaredSource.coordinate("com.example:ext:" + version);
  }
}
