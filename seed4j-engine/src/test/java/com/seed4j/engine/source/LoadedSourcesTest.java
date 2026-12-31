package com.seed4j.engine.source;

import static com.seed4j.engine.source.SourceJars.moduleProvider;
import static com.seed4j.engine.source.SourceJars.services;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModule;
import com.seed4j.api.resource.Seed4JDependenciesVersionsProvider;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.seed4j.api.resource.Seed4JModuleServices;
import com.seed4j.engine.Seed4JDeclaredSource;
import com.seed4j.engine.Seed4JDeclaredSource.LocalSource;
import com.seed4j.engine.source.Seed4JModuleSources.SourceContent;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class LoadedSourcesTest {

  private static final ClassLoader HOST = Seed4JModule.class.getClassLoader();
  private static final String PROVIDER = "com.example.loaded.LoadedModuleResource";
  private static final String SHARED_TEMPLATE = "generator/toolkit/shared.txt.mustache";

  @TempDir
  private Path folder;

  private final List<Seed4JModuleSources> openedSources = new ArrayList<>();

  @Test
  void shouldDiscoverProvidersOfSourceJar() {
    Path jar = moduleJar(folder, "loaded.jar", "loaded-module");

    List<SourceContent> contents = load(Seed4JDeclaredSource.path(jar, List.of()));

    assertThat(contents).hasSize(1);
    assertThat(slugs(contents.getFirst())).containsExactly("loaded-module");
  }

  @Test
  void shouldCloseClassLoadersOfSources() throws Exception {
    Path jar = SourceJars.jar(
      folder,
      "closed.jar",
      Map.of(
        PROVIDER,
        moduleProvider(PROVIDER, "loaded-module"),
        "com.example.loaded.NotYetLoaded",
        "package com.example.loaded; public class NotYetLoaded {}"
      ),
      Map.ofEntries(services(Seed4JModuleResourceProvider.class, PROVIDER))
    );
    Seed4JModuleSources sources = Seed4JModuleSources.loaded(located(Seed4JDeclaredSource.path(jar, List.of())), HOST);
    ClassLoader loader = sources.all().getFirst().modules().getFirst().getClass().getClassLoader();

    sources.close();

    assertThatThrownBy(() -> loader.loadClass("com.example.loaded.NotYetLoaded")).isInstanceOf(ClassNotFoundException.class);
  }

  @Test
  void shouldDiscoverProvidersOfClassesFolder() {
    Path classes = SourceJars.classesFolder(
      folder.resolve("classes"),
      Map.of(PROVIDER, moduleProvider(PROVIDER, "loaded-module")),
      Map.ofEntries(services(Seed4JModuleResourceProvider.class, PROVIDER))
    );

    List<SourceContent> contents = load(Seed4JDeclaredSource.path(classes, List.of()));

    assertThat(slugs(contents.getFirst())).containsExactly("loaded-module");
    assertThat(contents.getFirst().source().id().value()).isEqualTo(realPath(classes).toString());
  }

  @Test
  void shouldKeepDeclarationOrder() {
    Path first = moduleJar(folder, "b.jar", "module-b");
    Path second = moduleJar(folder, "a.jar", "module-a");

    List<SourceContent> contents = load(Seed4JDeclaredSource.path(first, List.of()), Seed4JDeclaredSource.path(second, List.of()));

    assertThat(contents).extracting(LoadedSourcesTest::slugs).containsExactly(List.of("module-b"), List.of("module-a"));
  }

  @Test
  void shouldIgnoreProvidersOfDependencies() {
    Path jar = moduleJar(folder, "loaded.jar", "loaded-module");
    String dependencyProvider = "com.example.dependency.DependencyModuleResource";
    Path dependency = SourceJars.jar(
      folder,
      "dependency.jar",
      Map.of(dependencyProvider, moduleProvider(dependencyProvider, "from-dependency")),
      Map.ofEntries(services(Seed4JModuleResourceProvider.class, dependencyProvider))
    );

    List<SourceContent> contents = load(Seed4JDeclaredSource.path(jar, List.of(dependency)));

    assertThat(slugs(contents.getFirst())).containsExactly("loaded-module");
  }

  @Test
  void shouldReadTemplateFromDependencyOfSource() {
    Path jar = moduleJar(folder, "loaded.jar", "loaded-module");
    Path dependency = resourcesJar("dependency.jar", "from dependency");

    List<SourceContent> contents = load(Seed4JDeclaredSource.path(jar, List.of(dependency)));

    assertThat(read(contents.getFirst(), SHARED_TEMPLATE)).isEqualTo("from dependency");
  }

  @Test
  void shouldReadOwnTemplateBeforeDependency() {
    Path jar = SourceJars.jar(
      folder,
      "loaded.jar",
      Map.of(PROVIDER, moduleProvider(PROVIDER, "loaded-module")),
      Map.ofEntries(services(Seed4JModuleResourceProvider.class, PROVIDER), Map.entry(SHARED_TEMPLATE, "from source"))
    );
    Path dependency = resourcesJar("dependency.jar", "from dependency");

    List<SourceContent> contents = load(Seed4JDeclaredSource.path(jar, List.of(dependency)));

    assertThat(read(contents.getFirst(), SHARED_TEMPLATE)).isEqualTo("from source");
  }

  @Test
  void shouldReadDependenciesInDeclarationOrder() {
    Path jar = moduleJar(folder, "loaded.jar", "loaded-module");
    Path first = resourcesJar("first.jar", "from first");
    Path second = resourcesJar("second.jar", "from second");

    List<SourceContent> contents = load(Seed4JDeclaredSource.path(jar, List.of(first, second)));

    assertThat(read(contents.getFirst(), SHARED_TEMPLATE)).isEqualTo("from first");
    assertThat(contents.getFirst().source().contains(SHARED_TEMPLATE)).isTrue();
  }

  @Test
  void shouldIgnoreProvidersOfHost() {
    Path jar = moduleJar(folder, "loaded.jar", "loaded-module");

    List<SourceContent> contents = load(Seed4JDeclaredSource.path(jar, List.of()));

    assertThat(contents.getFirst().modules()).hasSize(1);
    assertThat(contents.getFirst().versions()).isEmpty();
  }

  @Test
  void shouldDiscoverDependenciesVersionsProviders() {
    String versions = "com.example.loaded.LoadedVersions";
    Path jar = SourceJars.jar(
      folder,
      "versions.jar",
      Map.of(
        versions,
        """
        package com.example.loaded;

        import com.seed4j.api.resource.Seed4JDependenciesVersions;
        import com.seed4j.api.resource.Seed4JDependenciesVersionsProvider;

        public class LoadedVersions implements Seed4JDependenciesVersionsProvider {

          @Override
          public Seed4JDependenciesVersions get() {
            return Seed4JDependenciesVersions.builder().maven("/generator/loaded/pom.xml").build();
          }
        }
        """
      ),
      Map.ofEntries(services(Seed4JDependenciesVersionsProvider.class, versions))
    );

    List<SourceContent> contents = load(Seed4JDeclaredSource.path(jar, List.of()));

    assertThat(contents.getFirst().modules()).isEmpty();
    assertThat(contents.getFirst().versions()).hasSize(1);
  }

  @Test
  void shouldMatchLocationWithSpaceAndAccent() {
    Path jar = moduleJar(folder.resolve("my sources é"), "loaded.jar", "loaded-module");

    List<SourceContent> contents = load(Seed4JDeclaredSource.path(jar, List.of()));

    assertThat(slugs(contents.getFirst())).containsExactly("loaded-module");
  }

  @Test
  void shouldNameResolvedSourceByItsName() {
    Path jar = moduleJar(folder, "resolved.jar", "loaded-module");

    List<SourceContent> contents = opened(
      Seed4JModuleSources.loaded(List.of(LocatedSource.resolved("com.example:ext:1.0.0", jar, List.of())), HOST)
    ).all();

    assertThat(contents.getFirst().source().id()).isEqualTo(new Seed4JModuleSourceId("com.example:ext:1.0.0"));
  }

  @Test
  void shouldNameResolvedSourceInErrors() {
    Path jar = SourceJars.jar(folder, "empty-resolved.jar", Map.of(), Map.of("empty.txt", "empty"));

    assertThatThrownBy(() -> Seed4JModuleSources.loaded(List.of(LocatedSource.resolved("com.example:empty:1.0.0", jar, List.of())), HOST))
      .isExactlyInstanceOf(EmptySourceException.class)
      .hasMessageContaining("com.example:empty:1.0.0");
  }

  @Test
  void shouldRejectMissingPath() {
    Path missing = folder.resolve("missing.jar");

    assertThatThrownBy(() -> load(Seed4JDeclaredSource.path(missing, List.of())))
      .isExactlyInstanceOf(UnknownSourcePathException.class)
      .hasMessageContaining(missing.toString());
  }

  @Test
  void shouldRejectMissingDependencyPath() {
    Path jar = moduleJar(folder, "loaded.jar", "loaded-module");
    Path missing = folder.resolve("missing-dependency.jar");

    assertThatThrownBy(() -> load(Seed4JDeclaredSource.path(jar, List.of(missing))))
      .isExactlyInstanceOf(UnknownSourcePathException.class)
      .hasMessageContaining(missing.toString());
  }

  @Test
  void shouldRejectSourceWithoutProviders() {
    Path jar = SourceJars.jar(folder, "empty.jar", Map.of(), Map.of("empty.txt", "empty"));

    assertThatThrownBy(() -> load(Seed4JDeclaredSource.path(jar, List.of())))
      .isExactlyInstanceOf(EmptySourceException.class)
      .hasMessageContaining(realPath(jar).toString())
      .hasMessageContaining("declares no module nor dependencies versions");
  }

  @Test
  void shouldIgnoreHostProvidersWithoutFileLocation() {
    String hostProvider = "com.example.host.HostModuleResource";
    Path hostClasses = SourceJars.classesFolder(
      folder.resolve("host-classes"),
      Map.of(hostProvider, moduleProvider(hostProvider, "from-host")),
      Map.ofEntries(services(Seed4JModuleResourceProvider.class, hostProvider))
    );
    Path jar = moduleJar(folder, "loaded.jar", "loaded-module");

    List<SourceContent> contents = opened(
      Seed4JModuleSources.loaded(located(Seed4JDeclaredSource.path(jar, List.of())), new LocationlessClassLoader(hostClasses))
    ).all();

    assertThat(slugs(contents.getFirst())).containsExactly("loaded-module");
  }

  @Test
  void shouldRejectSourceDeclaredTwice() {
    Path jar = moduleJar(folder, "loaded.jar", "loaded-module");
    Path sameJar = folder.resolve(".").resolve("loaded.jar");

    assertThatThrownBy(() -> load(Seed4JDeclaredSource.path(jar, List.of()), Seed4JDeclaredSource.path(sameJar, List.of())))
      .isExactlyInstanceOf(DuplicatedSourceException.class)
      .hasMessageContaining(realPath(jar).toString())
      .hasMessageContaining("declared several times");
  }

  @Test
  void shouldNameSourceOfUnknownProviderClass() {
    Path jar = SourceJars.jar(
      folder,
      "unknown-provider.jar",
      Map.of(),
      Map.ofEntries(services(Seed4JModuleResourceProvider.class, "com.example.Missing"))
    );

    assertThatThrownBy(() -> load(Seed4JDeclaredSource.path(jar, List.of())))
      .isExactlyInstanceOf(UnreadableSourceException.class)
      .hasMessageContaining(realPath(jar).toString())
      .hasMessageContaining("com.example.Missing");
  }

  @Test
  void shouldNameSourceOfFailingProvider() {
    String failing = "com.example.failing.FailingResource";
    Path jar = SourceJars.jar(
      folder,
      "failing-provider.jar",
      Map.of(
        failing,
        """
        package com.example.failing;

        import com.seed4j.api.resource.Seed4JModuleResource;
        import com.seed4j.api.resource.Seed4JModuleResourceProvider;
        import com.seed4j.api.resource.Seed4JModuleServices;

        public class FailingResource implements Seed4JModuleResourceProvider {

          public FailingResource() {
            throw new IllegalStateException("broken provider");
          }

          @Override
          public Seed4JModuleResource get(Seed4JModuleServices services) {
            throw new UnsupportedOperationException();
          }
        }
        """
      ),
      Map.ofEntries(services(Seed4JModuleResourceProvider.class, failing))
    );

    assertThatThrownBy(() -> load(Seed4JDeclaredSource.path(jar, List.of())))
      .isExactlyInstanceOf(UnreadableSourceException.class)
      .hasMessageContaining(realPath(jar).toString())
      .hasMessageContaining(failing);
  }

  @Test
  void shouldNameSourceWithItsReadablePath() {
    Path jar = moduleJar(folder.resolve("my sources é"), "loaded.jar", "loaded-module");

    List<SourceContent> contents = load(Seed4JDeclaredSource.path(jar, List.of()));

    assertThat(contents.getFirst().source().id().value()).isEqualTo(realPath(jar).toString());
  }

  private static Path realPath(Path path) {
    try {
      return path.toRealPath();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * A host class loader defining its classes without file location, as the nested jars of an executable Spring Boot jar.
   */
  private static final class LocationlessClassLoader extends ClassLoader {

    private final Path classes;

    private LocationlessClassLoader(Path classes) {
      super(HOST);
      this.classes = classes;
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
      try {
        byte[] bytes = Files.readAllBytes(classes.resolve(name.replace('.', '/') + ".class"));

        return defineClass(name, bytes, 0, bytes.length);
      } catch (IOException e) {
        throw new ClassNotFoundException(name, e);
      }
    }

    @Override
    protected Enumeration<URL> findResources(String name) throws IOException {
      Path resource = classes.resolve(name);
      if (Files.notExists(resource)) {
        return Collections.emptyEnumeration();
      }

      return Collections.enumeration(List.of(resource.toUri().toURL()));
    }
  }

  private Path resourcesJar(String name, String templateContent) {
    return SourceJars.jar(folder, name, Map.of(), Map.of(SHARED_TEMPLATE, templateContent));
  }

  private static String read(SourceContent content, String path) {
    return new String(content.source().read(path).orElseThrow(), StandardCharsets.UTF_8);
  }

  private static Path moduleJar(Path folder, String name, String slug) {
    return SourceJars.jar(
      folder,
      name,
      Map.of(PROVIDER, moduleProvider(PROVIDER, slug)),
      Map.ofEntries(services(Seed4JModuleResourceProvider.class, PROVIDER))
    );
  }

  private List<SourceContent> load(LocalSource... sources) {
    return opened(Seed4JModuleSources.loaded(located(sources), HOST)).all();
  }

  private static List<LocatedSource> located(LocalSource... sources) {
    return Stream.of(sources)
      .map(source -> LocatedSource.local(source.location(), source.dependencies()))
      .toList();
  }

  private Seed4JModuleSources opened(Seed4JModuleSources sources) {
    openedSources.add(sources);

    return sources;
  }

  @AfterEach
  void closeSources() {
    openedSources.forEach(Seed4JModuleSources::close);
  }

  private static List<String> slugs(SourceContent content) {
    return content
      .modules()
      .stream()
      .map(provider -> provider.get(mock(Seed4JModuleServices.class)).slug().get())
      .toList();
  }
}
