package com.seed4j.engine.sourcesresolution;

import static com.seed4j.engine.sourcesresolution.TestRepository.dependencies;
import static com.seed4j.engine.sourcesresolution.TestRepository.dependency;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.engine.Seed4JDeclaredSource;
import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class MimaSourcesResolverTest {

  private static final String API = "com.seed4j:seed4j-api:3.0.0";
  private static final MavenSource EXT = Seed4JDeclaredSource.coordinate("com.example:ext:1.0.0");
  private static final MavenSource OTHER = Seed4JDeclaredSource.coordinate("com.example:other:1.0.0");
  private static final MavenSource ALL = Seed4JDeclaredSource.coordinate("com.example:all:1.0.0");

  @TempDir
  private Path folder;

  @Test
  void shouldResolveSourceWithItsTransitiveDependencies() {
    TestRepository repository = TestRepository.in(folder);
    Path deep = repository.installLibrary("com.example:deep:1.0.0", "");
    Path lib = repository.installLibrary("com.example:lib:1.0.0", dependencies(dependency("com.example:deep:1.0.0", "compile")));
    Path ext = repository.installLibrary(
      "com.example:ext:1.0.0",
      dependencies(dependency(API, "provided"), dependency("com.example:lib:1.0.0", "compile"))
    );

    ResolvedSource resolved = resolve(repository, EXT).getFirst();

    assertThat(resolved.source()).isEqualTo(EXT);
    assertThat(resolved.jar()).isEqualTo(ext);
    assertThat(resolved.dependencies()).containsExactlyInAnyOrder(lib, deep);
  }

  @Test
  void shouldNotResolveSeed4JApi() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary("com.example:lib:1.0.0", dependencies(dependency(API, "compile")));
    repository.installLibrary(
      "com.example:ext:1.0.0",
      dependencies(dependency(API, "provided"), dependency("com.example:lib:1.0.0", "compile"))
    );

    ResolvedSource resolved = resolve(repository, EXT).getFirst();

    assertThat(resolved.dependencies()).noneMatch(path -> path.toString().contains("seed4j-api"));
    assertThat(resolved.apiVersion()).isEqualTo(new Seed4JApiVersion(3, 0));
  }

  @Test
  void shouldFindSeed4JApiAmongOtherDependencies() {
    TestRepository repository = TestRepository.in(folder);
    Path util = repository.installLibrary("org.other:util:1.0.0", "");
    Path coreModules = repository.installLibrary("com.seed4j:seed4j-core-modules:3.0.0", "");
    repository.installLibrary(
      "com.example:ext:1.0.0",
      dependencies(
        dependency("org.other:util:1.0.0", "compile"),
        dependency("com.seed4j:seed4j-core-modules:3.0.0", "compile"),
        dependency("com.seed4j:seed4j-api:3.2.0", "provided")
      )
    );

    ResolvedSource resolved = resolve(repository, EXT).getFirst();

    assertThat(resolved.dependencies()).containsExactlyInAnyOrder(util, coreModules);
    assertThat(resolved.apiVersion()).isEqualTo(new Seed4JApiVersion(3, 2));
  }

  @Test
  void shouldUseLocalRepositoryOfSettings() {
    TestRepository repository = TestRepository.in(folder);
    Path ext = repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));

    ResolvedSource resolved = new MimaSourcesResolver(repository.resolutionWithSettingsLocalRepository()).resolve(List.of(EXT)).getFirst();

    assertThat(resolved.jar()).isEqualTo(ext);
  }

  @Test
  void shouldReadSeed4JApiVersionFromParent() {
    TestRepository repository = TestRepository.in(folder);
    repository.installPom(
      "com.example:parent:1.0.0",
      """
      <packaging>pom</packaging>
      <dependencyManagement>
        <dependencies>
          <dependency>
            <groupId>com.seed4j</groupId>
            <artifactId>seed4j-api</artifactId>
            <version>3.4.1</version>
          </dependency>
        </dependencies>
      </dependencyManagement>
      """
    );
    repository.installLibrary(
      "com.example:ext:1.0.0",
      """
      <parent>
        <groupId>com.example</groupId>
        <artifactId>parent</artifactId>
        <version>1.0.0</version>
      </parent>
      <dependencies>
        <dependency>
          <groupId>com.seed4j</groupId>
          <artifactId>seed4j-api</artifactId>
          <scope>provided</scope>
        </dependency>
      </dependencies>
      """
    );

    assertThat(resolve(repository, EXT).getFirst().apiVersion()).isEqualTo(new Seed4JApiVersion(3, 4));
  }

  @Test
  void shouldResolveWhenThreadContextClassLoaderDoesNotSeeMima() throws IOException {
    TestRepository repository = TestRepository.in(folder);
    Path ext = repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));
    Thread thread = Thread.currentThread();
    ClassLoader original = thread.getContextClassLoader();

    try (URLClassLoader bootstrapOnly = new URLClassLoader(new URL[0], null)) {
      thread.setContextClassLoader(bootstrapOnly);

      assertThat(resolve(repository, EXT).getFirst().jar()).isEqualTo(ext);
    } finally {
      thread.setContextClassLoader(original);
    }
  }

  @Test
  void shouldReadSeed4JApiVersionFromProperty() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary(
      "com.example:ext:1.0.0",
      "<properties><seed4j-api.version>3.4.1</seed4j-api.version></properties>"
        + dependencies(dependency("com.seed4j:seed4j-api:${seed4j-api.version}", "provided"))
    );

    assertThat(resolve(repository, EXT).getFirst().apiVersion()).isEqualTo(new Seed4JApiVersion(3, 4));
  }

  @Test
  void shouldIgnoreTestDependencies() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary(
      "com.example:ext:1.0.0",
      dependencies(dependency(API, "provided"), dependency("com.example:absent-test-library:1.0.0", "test"))
    );

    assertThat(resolve(repository, EXT).getFirst().dependencies()).isEmpty();
  }

  @Test
  void shouldRejectSourceWithoutSeed4JApi() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary("com.example:ext:1.0.0", "");

    assertThatThrownBy(() -> resolve(repository, EXT))
      .isExactlyInstanceOf(MissingSeed4JApiException.class)
      .hasMessageContaining("com.example:ext:1.0.0");
  }

  @Test
  void shouldNameRepositoriesOfUnknownCoordinate() {
    TestRepository repository = TestRepository.in(folder);
    MavenSource missing = Seed4JDeclaredSource.coordinate("com.example:missing:1.0.0");

    assertThatThrownBy(() ->
      new MimaSourcesResolver(repository.resolutionWithMirror("test-mirror", "http://localhost:1/repo")).resolve(List.of(missing))
    )
      .isExactlyInstanceOf(UnresolvableSourceException.class)
      .hasMessageContaining("com.example:missing:1.0.0")
      .hasMessageContaining("(offline)")
      .hasMessageContaining("test-mirror")
      .hasMessageContaining("http://localhost:1/repo");
  }

  @Test
  void shouldNotSayOfflineWhenOnline() {
    TestRepository repository = TestRepository.in(folder);
    MavenSource missing = Seed4JDeclaredSource.coordinate("com.example:missing:1.0.0");

    assertThatThrownBy(() ->
      new MimaSourcesResolver(repository.resolutionWithMirror("refusing-mirror", "http://localhost:1/repo").offline(false)).resolve(
        List.of(missing)
      )
    )
      .isExactlyInstanceOf(UnresolvableSourceException.class)
      .hasMessageContaining("refusing-mirror")
      .hasMessageNotContaining("(offline)");
  }

  @Test
  void shouldResolveSeveralSourcesInOrder() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));
    repository.installLibrary("com.example:other:2.0.0", dependencies(dependency("com.seed4j:seed4j-api:3.1.0", "provided")));
    MavenSource other = Seed4JDeclaredSource.coordinate("com.example:other:2.0.0");

    List<ResolvedSource> resolved = resolve(repository, other, EXT);

    assertThat(resolved).extracting(ResolvedSource::source).containsExactly(other, EXT);
    assertThat(resolved).extracting(ResolvedSource::declared).containsExactly(other, EXT);
  }

  @Test
  void shouldResolveEachSourceOfAnAggregator() {
    TestRepository repository = TestRepository.in(folder);
    Path ext = repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));
    Path other = repository.installLibrary("com.example:other:1.0.0", dependencies(dependency(API, "provided")));
    repository.installAggregator(
      "com.example:all:1.0.0",
      dependencies(dependency("com.example:ext:1.0.0", "compile"), dependency("com.example:other:1.0.0", "runtime"))
    );

    List<ResolvedSource> resolved = resolve(repository, ALL);

    assertThat(resolved).extracting(ResolvedSource::source).containsExactly(EXT, OTHER);
    assertThat(resolved).extracting(ResolvedSource::declared).containsOnly(ALL);
    assertThat(resolved).extracting(ResolvedSource::jar).containsExactly(ext, other);
  }

  @Test
  void shouldResolveNestedAggregators() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));
    repository.installLibrary("com.example:other:1.0.0", dependencies(dependency(API, "provided")));
    repository.installAggregator("com.example:clients:1.0.0", dependencies(dependency("com.example:other:1.0.0", "compile")));
    repository.installAggregator(
      "com.example:all:1.0.0",
      dependencies(dependency("com.example:ext:1.0.0", "compile"), dependency("com.example:clients:1.0.0", "compile"))
    );

    assertThat(resolve(repository, ALL)).extracting(ResolvedSource::source).containsExactly(EXT, OTHER);
  }

  @Test
  void shouldResolveAggregatedSourcesAtManagedVersions() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));
    repository.installAggregator(
      "com.example:all:1.0.0",
      """
      <dependencyManagement>%s</dependencyManagement>
      <dependencies>
        <dependency>
          <groupId>com.example</groupId>
          <artifactId>ext</artifactId>
        </dependency>
      </dependencies>
      """.formatted(dependencies(dependency("com.example:ext:1.0.0", "compile")))
    );

    assertThat(resolve(repository, ALL)).extracting(ResolvedSource::source).containsExactly(EXT);
  }

  @Test
  void shouldIgnoreTestAndOptionalDependenciesOfAnAggregator() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));
    repository.installAggregator(
      "com.example:all:1.0.0",
      """
      <dependencies>
        %s
        %s
        <dependency>
          <groupId>com.example</groupId>
          <artifactId>absent-optional</artifactId>
          <version>1.0.0</version>
          <optional>true</optional>
        </dependency>
      </dependencies>
      """.formatted(dependency("com.example:ext:1.0.0", "compile"), dependency("com.example:absent-test:1.0.0", "test"))
    );

    assertThat(resolve(repository, ALL)).extracting(ResolvedSource::source).containsExactly(EXT);
  }

  @Test
  void shouldLoadOnceASourceReachedTwice() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));
    repository.installLibrary("com.example:other:1.0.0", dependencies(dependency(API, "provided")));
    repository.installAggregator("com.example:clients:1.0.0", dependencies(dependency("com.example:other:1.0.0", "compile")));
    repository.installAggregator(
      "com.example:all:1.0.0",
      dependencies(dependency("com.example:ext:1.0.0", "compile"), dependency("com.example:clients:1.0.0", "compile"))
    );
    MavenSource clients = Seed4JDeclaredSource.coordinate("com.example:clients:1.0.0");

    assertThat(resolve(repository, ALL, EXT))
      .extracting(ResolvedSource::source)
      .containsExactly(EXT, OTHER);
    assertThat(resolve(repository, clients, ALL))
      .extracting(ResolvedSource::source)
      .containsExactly(OTHER, EXT);
  }

  @Test
  void shouldLoadOnceASourceOfTwoAggregators() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));
    repository.installLibrary("com.example:other:1.0.0", dependencies(dependency(API, "provided")));
    repository.installAggregator("com.example:clients:1.0.0", dependencies(dependency("com.example:other:1.0.0", "compile")));
    repository.installAggregator(
      "com.example:all:1.0.0",
      dependencies(dependency("com.example:ext:1.0.0", "compile"), dependency("com.example:other:1.0.0", "compile"))
    );
    MavenSource clients = Seed4JDeclaredSource.coordinate("com.example:clients:1.0.0");

    assertThat(resolve(repository, ALL, clients))
      .extracting(ResolvedSource::source)
      .containsExactly(EXT, OTHER);
  }

  @Test
  void shouldNameRepositoriesOfACoordinateWithoutJar() {
    TestRepository repository = TestRepository.in(folder);
    repository.installPom("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));

    assertThatThrownBy(() -> resolve(repository, EXT))
      .isExactlyInstanceOf(UnresolvableSourceException.class)
      .hasMessageContaining("com.example:ext:1.0.0");
  }

  @Test
  void shouldRejectASourceDeclaredTwice() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));

    assertThatThrownBy(() -> resolve(repository, EXT, EXT))
      .isExactlyInstanceOf(DuplicatedCoordinateException.class)
      .hasMessageContaining("com.example:ext:1.0.0");
  }

  @Test
  void shouldRejectAnAggregatorDeclaredTwice() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));
    repository.installAggregator("com.example:all:1.0.0", dependencies(dependency("com.example:ext:1.0.0", "compile")));

    assertThatThrownBy(() -> resolve(repository, ALL, ALL)).isExactlyInstanceOf(DuplicatedCoordinateException.class);
    assertThatThrownBy(() -> resolve(repository, ALL, EXT, EXT)).isExactlyInstanceOf(DuplicatedCoordinateException.class);
  }

  @Test
  void shouldResolveARelocatedCoordinateAsItsTarget() {
    TestRepository repository = TestRepository.in(folder);
    Path ext = repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));
    repository.installPom(
      "com.example:old:1.0.0",
      """
      <packaging>pom</packaging>
      <distributionManagement>
        <relocation>
          <artifactId>ext</artifactId>
        </relocation>
      </distributionManagement>
      """
    );
    MavenSource old = Seed4JDeclaredSource.coordinate("com.example:old:1.0.0");

    ResolvedSource resolved = resolve(repository, old).getFirst();

    assertThat(resolved.source()).isEqualTo(old);
    assertThat(resolved.jar()).isEqualTo(ext);
  }

  @Test
  void shouldNotTakeAnUnreadablePomForAnAggregator() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary("com.example:ext:1.0.0", "<packaging>pom</packaging><unclosed>");

    assertThatThrownBy(() -> resolve(repository, EXT)).isExactlyInstanceOf(MissingSeed4JApiException.class);
  }

  @Test
  void shouldFindAnAggregatorWhateverTheXmlParserOfTheApplication() {
    TestRepository repository = TestRepository.in(folder);
    repository.installLibrary("com.example:ext:1.0.0", dependencies(dependency(API, "provided")));
    repository.installAggregator("com.example:all:1.0.0", dependencies(dependency("com.example:ext:1.0.0", "compile")));
    String property = DocumentBuilderFactory.class.getName();
    String previous = System.getProperty(property);
    System.setProperty(property, RestrictedDocumentBuilderFactory.class.getName());

    try {
      assertThat(resolve(repository, ALL)).extracting(ResolvedSource::source).containsExactly(EXT);
    } finally {
      if (previous == null) {
        System.clearProperty(property);
      } else {
        System.setProperty(property, previous);
      }
    }
  }

  /**
   * An XML parser refusing every feature, as some parsers an application can bring do.
   */
  public static final class RestrictedDocumentBuilderFactory extends DocumentBuilderFactory {

    @Override
    public DocumentBuilder newDocumentBuilder() throws ParserConfigurationException {
      throw new ParserConfigurationException("Restricted parser");
    }

    @Override
    public void setAttribute(String name, Object value) {
      throw new IllegalArgumentException(name);
    }

    @Override
    public Object getAttribute(String name) {
      throw new IllegalArgumentException(name);
    }

    @Override
    public void setFeature(String name, boolean value) throws ParserConfigurationException {
      throw new ParserConfigurationException(name);
    }

    @Override
    public boolean getFeature(String name) throws ParserConfigurationException {
      throw new ParserConfigurationException(name);
    }
  }

  @Test
  void shouldRejectAnAggregatorWithoutSource() {
    TestRepository repository = TestRepository.in(folder);
    repository.installAggregator("com.example:all:1.0.0", dependencies(dependency("com.example:absent-test:1.0.0", "test")));

    assertThatThrownBy(() -> resolve(repository, ALL))
      .isExactlyInstanceOf(EmptyAggregatorException.class)
      .hasMessageContaining("com.example:all:1.0.0");
  }

  private static List<ResolvedSource> resolve(TestRepository repository, MavenSource... sources) {
    return new MimaSourcesResolver(repository.resolution()).resolve(List.of(sources));
  }
}
