package com.seed4j.engine;

import static com.seed4j.engine.TemplateModuleJars.moduleJar;
import static com.seed4j.engine.TemplateModuleJars.properties;
import static com.seed4j.engine.TemplateModuleJars.templateModuleJar;
import static com.seed4j.engine.sourcesresolution.TestRepository.dependencies;
import static com.seed4j.engine.sourcesresolution.TestRepository.dependency;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.seed4j.engine.source.SourceJars;
import com.seed4j.engine.sourcesresolution.Seed4JApiVersion;
import com.seed4j.engine.sourcesresolution.TestRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class MavenSourcesEngineTest {

  private static final String LOADED = "com.example:loaded:1.0.0";
  private static final String FIRST = "com.example:first:1.0.0";
  private static final String SECOND = "com.example:second:1.0.0";
  private static final String ALL = "com.example:all:1.0.0";
  private static final Seed4JApiVersion HOST = Seed4JApiVersion.host();
  private static final String HOST_RELEASE = HOST.major() + "." + HOST.minor() + ".0";

  @TempDir
  private Path folder;

  @Test
  void shouldApplyModuleOfCoordinateSource(@TempDir Path project) throws IOException {
    TestRepository repository = TestRepository.in(folder);
    repository.install(LOADED, templateModuleJar(folder, "loaded.jar"), needingApi(HOST.major() + "." + HOST.minor() + ".0"));

    try (Seed4JEngine engine = engine(repository, Seed4JDeclaredSource.coordinate(LOADED))) {
      assertThat(engine.modules().stream())
        .extracting(resource -> resource.slug().get())
        .containsExactly("loaded-module");

      engine.apply(new Seed4JModuleToApply(new Seed4JModuleSlug("loaded-module"), properties(project)));
    }

    assertThat(Files.readString(project.resolve("LOADED.md"))).contains("Loaded from myapp");
  }

  @Test
  void shouldKeepDeclarationOrderOfLocalAndCoordinateSources() {
    TestRepository repository = TestRepository.in(folder);
    repository.install(LOADED, moduleJar(folder, "coordinate.jar"), needingApi(HOST.major() + "." + HOST.minor() + ".0"));
    Path local = moduleJar(folder, "local.jar");

    assertThatThrownBy(() -> engine(repository, Seed4JDeclaredSource.path(local, List.of()), Seed4JDeclaredSource.coordinate(LOADED)))
      .isInstanceOfSatisfying(Seed4JSourceException.class, exception -> assertThat(exception.key().get()).isEqualTo("duplicated-slug"))
      .message()
      .containsSubsequence("local.jar", LOADED);
  }

  @Test
  void shouldRejectSourceNeedingNewerSeed4JApi() {
    TestRepository repository = TestRepository.in(folder);
    String newer = HOST.major() + "." + (HOST.minor() + 1) + ".0";
    repository.install(LOADED, templateModuleJar(folder, "loaded.jar"), needingApi(newer));

    assertThatThrownBy(() -> engine(repository, Seed4JDeclaredSource.coordinate(LOADED)))
      .isInstanceOfSatisfying(Seed4JSourceException.class, exception -> assertThat(exception.key().get()).isEqualTo("incompatible-source"))
      .hasMessageContaining(LOADED)
      .hasMessageContaining("seed4j-api " + HOST.major() + "." + (HOST.minor() + 1))
      .hasMessageContaining("seed4j-api " + HOST);
  }

  @Test
  void shouldRejectSourceOfOtherMajor() {
    TestRepository repository = TestRepository.in(folder);
    repository.install(LOADED, templateModuleJar(folder, "loaded.jar"), needingApi(HOST.major() + 1 + ".0.0"));

    assertThatThrownBy(() -> engine(repository, Seed4JDeclaredSource.coordinate(LOADED)))
      .isInstanceOfSatisfying(Seed4JSourceException.class, exception -> assertThat(exception.key().get()).isEqualTo("incompatible-source"))
      .hasMessageContaining(HOST.major() + 1 + ".0");
  }

  @Test
  void shouldBuildFromCacheWithoutRepository() throws IOException {
    TestRepository repository = TestRepository.in(folder);
    Path jar = repository.install(LOADED, templateModuleJar(folder, "loaded.jar"), needingApi(HOST.major() + "." + HOST.minor() + ".0"));
    engine(repository, Seed4JDeclaredSource.coordinate(LOADED)).close();
    Files.delete(jar.resolveSibling("loaded-1.0.0.pom"));

    try (Seed4JEngine engine = engine(repository, Seed4JDeclaredSource.coordinate(LOADED))) {
      assertThat(engine.modules().stream())
        .extracting(resource -> resource.slug().get())
        .containsExactly("loaded-module");
    }
  }

  @Test
  void shouldApplyModulesOfAnAggregator() {
    TestRepository repository = TestRepository.in(folder);
    repository.install(FIRST, slugJar("first", "first-module"), needingApi(HOST_RELEASE));
    repository.install(SECOND, slugJar("second", "second-module"), needingApi(HOST_RELEASE));
    repository.install(LOADED, slugJar("loaded", "loaded-module"), needingApi(HOST_RELEASE));
    repository.installAggregator(ALL, dependencies(dependency(FIRST, "compile"), dependency(SECOND, "compile")));
    Path local = slugJar("local", "local-module");

    try (
      Seed4JEngine engine = engine(
        repository,
        Seed4JDeclaredSource.path(local, List.of()),
        Seed4JDeclaredSource.coordinate(ALL),
        Seed4JDeclaredSource.coordinate(LOADED)
      )
    ) {
      assertThat(engine.modules().stream())
        .extracting(resource -> resource.slug().get())
        .containsExactlyInAnyOrder("local-module", "first-module", "second-module", "loaded-module");
    }
  }

  @Test
  void shouldKeepAggregatedSourcesAtThePlaceOfTheirAggregator() {
    TestRepository repository = TestRepository.in(folder);
    repository.install(FIRST, slugJar("first", "first-module"), needingApi(HOST_RELEASE));
    repository.install(SECOND, slugJar("second", "shared-module"), needingApi(HOST_RELEASE));
    repository.install(LOADED, slugJar("loaded", "shared-module"), needingApi(HOST_RELEASE));
    repository.installAggregator(ALL, dependencies(dependency(FIRST, "compile"), dependency(SECOND, "compile")));

    assertThatThrownBy(() -> engine(repository, Seed4JDeclaredSource.coordinate(ALL), Seed4JDeclaredSource.coordinate(LOADED)))
      .isInstanceOfSatisfying(Seed4JSourceException.class, exception -> assertThat(exception.key().get()).isEqualTo("duplicated-slug"))
      .message()
      .containsSubsequence(SECOND, LOADED);
  }

  @Test
  void shouldRejectAnIncompatibleAggregatedSource() {
    TestRepository repository = TestRepository.in(folder);
    repository.install(FIRST, slugJar("first", "first-module"), needingApi(HOST_RELEASE));
    repository.install(SECOND, slugJar("second", "second-module"), needingApi(HOST.major() + "." + (HOST.minor() + 1) + ".0"));
    repository.installAggregator(ALL, dependencies(dependency(FIRST, "compile"), dependency(SECOND, "compile")));

    assertThatThrownBy(() -> engine(repository, Seed4JDeclaredSource.coordinate(ALL)))
      .isInstanceOfSatisfying(Seed4JSourceException.class, exception -> assertThat(exception.key().get()).isEqualTo("incompatible-source"))
      .hasMessageContaining(SECOND);
  }

  @Test
  void shouldBuildAnAggregatorFromCacheWithoutRepository() throws IOException {
    TestRepository repository = TestRepository.in(folder);
    repository.install(FIRST, slugJar("first", "first-module"), needingApi(HOST_RELEASE));
    repository.install(SECOND, slugJar("second", "second-module"), needingApi(HOST_RELEASE));
    repository.installAggregator(ALL, dependencies(dependency(FIRST, "compile"), dependency(SECOND, "compile")));
    engine(repository, Seed4JDeclaredSource.coordinate(ALL)).close();
    try (Stream<Path> poms = Files.walk(repository.localRepository())) {
      for (Path pom : poms.filter(file -> file.toString().endsWith(".pom")).toList()) {
        Files.delete(pom);
      }
    }

    try (Seed4JEngine engine = engine(repository, Seed4JDeclaredSource.coordinate(ALL))) {
      assertThat(engine.modules().stream())
        .extracting(resource -> resource.slug().get())
        .containsExactlyInAnyOrder("first-module", "second-module");
    }
  }

  private Path slugJar(String name, String slug) {
    String provider = "com.example." + name + ".ModuleResource";

    return SourceJars.jar(
      folder,
      name + ".jar",
      Map.of(provider, SourceJars.moduleProvider(provider, slug)),
      Map.ofEntries(SourceJars.services(Seed4JModuleResourceProvider.class, provider))
    );
  }

  private static Seed4JEngine engine(TestRepository repository, Seed4JDeclaredSource... sources) {
    return Seed4JEngine.builder().sources(List.of(sources)).sourcesResolution(repository.resolution()).build();
  }

  private static String needingApi(String version) {
    return dependencies(dependency("com.seed4j:seed4j-api:" + version, "provided"));
  }
}
