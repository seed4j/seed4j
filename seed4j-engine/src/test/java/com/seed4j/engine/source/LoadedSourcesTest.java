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
import com.seed4j.engine.source.Seed4JModuleSources.SourceContent;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class LoadedSourcesTest {

  private static final ClassLoader HOST = Seed4JModule.class.getClassLoader();
  private static final String PROVIDER = "com.example.loaded.LoadedModuleResource";

  @TempDir
  private Path folder;

  @Test
  void shouldDiscoverProvidersOfSourceJar() {
    Path jar = moduleJar(folder, "loaded.jar", "loaded-module");

    List<SourceContent> contents = load(Seed4JDeclaredSource.path(jar, List.of()));

    assertThat(contents).hasSize(1);
    assertThat(slugs(contents.getFirst())).containsExactly("loaded-module");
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
      .hasMessageContaining(jar.toString())
      .hasMessageContaining("declares no module nor dependencies versions");
  }

  private static Path moduleJar(Path folder, String name, String slug) {
    return SourceJars.jar(
      folder,
      name,
      Map.of(PROVIDER, moduleProvider(PROVIDER, slug)),
      Map.ofEntries(services(Seed4JModuleResourceProvider.class, PROVIDER))
    );
  }

  private static List<SourceContent> load(Seed4JDeclaredSource... sources) {
    return Seed4JModuleSources.loaded(List.of(sources), HOST).all();
  }

  private static List<String> slugs(SourceContent content) {
    return content
      .modules()
      .stream()
      .map(provider -> provider.get(mock(Seed4JModuleServices.class)).slug().get())
      .toList();
  }
}
