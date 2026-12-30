package com.seed4j.engine;

import static com.seed4j.engine.source.SourceJars.moduleProvider;
import static com.seed4j.engine.source.SourceJars.services;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.GeneratorException;
import com.seed4j.api.error.MissingMandatoryValueException;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.seed4j.engine.source.SourceJars;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class LoadedSourcesEngineTest {

  private static final String PROVIDER = "com.example.loaded.LoadedModuleResource";
  private static final String TEMPLATE = "generator/loaded/LOADED.md.mustache";

  @TempDir
  private Path folder;

  @Test
  void shouldListModulesOfLoadedSources() {
    try (
      Seed4JEngine engine = Seed4JEngine.builder()
        .sources(List.of(Seed4JDeclaredSource.path(templateModuleJar(), List.of())))
        .build()
    ) {
      assertThat(engine.modules().stream())
        .extracting(resource -> resource.slug().get())
        .containsExactly("loaded-module");
    }
  }

  @Test
  void shouldReleaseSourcesOnClose() {
    Seed4JEngine engine = Seed4JEngine.builder()
      .sources(List.of(Seed4JDeclaredSource.path(templateModuleJar(), List.of())))
      .build();
    ClassLoader loader = engine.modules().get(new Seed4JModuleSlug("loaded-module")).factory().getClass().getClassLoader();

    engine.close();

    assertThatThrownBy(() -> loader.loadClass("com.example.loaded.NotYetLoaded")).isInstanceOf(ClassNotFoundException.class);
  }

  @Test
  void shouldApplyModuleWithTemplateOfItsSource(@TempDir Path project) throws IOException {
    try (
      Seed4JEngine engine = Seed4JEngine.builder()
        .sources(List.of(Seed4JDeclaredSource.path(templateModuleJar(), List.of())))
        .build()
    ) {
      engine.apply(new Seed4JModuleToApply(new Seed4JModuleSlug("loaded-module"), properties(project)));
    }

    assertThat(Files.readString(project.resolve("LOADED.md"))).contains("Loaded from myapp");
  }

  @Test
  void shouldApplyModuleOfClassesFolderSource(@TempDir Path project) throws IOException {
    Path classes = SourceJars.classesFolder(folder.resolve("classes"), templateModuleSources(), templateModuleResources());
    try (
      Seed4JEngine engine = Seed4JEngine.builder()
        .sources(List.of(Seed4JDeclaredSource.path(classes, List.of())))
        .build()
    ) {
      engine.apply(new Seed4JModuleToApply(new Seed4JModuleSlug("loaded-module"), properties(project)));
    }

    assertThat(Files.readString(project.resolve("LOADED.md"))).contains("Loaded from myapp");
  }

  @Test
  void shouldRejectDuplicatedSlugAcrossLoadedSources() {
    Path first = moduleJar("first.jar");
    Path second = moduleJar("second.jar");
    Seed4JEngine.Seed4JEngineBuilder builder = Seed4JEngine.builder().sources(
      List.of(Seed4JDeclaredSource.path(first, List.of()), Seed4JDeclaredSource.path(second, List.of()))
    );

    assertThatThrownBy(builder::build)
      .isInstanceOfSatisfying(GeneratorException.class, exception -> assertThat(exception.key().get()).isEqualTo("duplicated-slug"))
      .hasMessageContaining("first.jar")
      .hasMessageContaining("second.jar");
  }

  @Test
  void shouldNotBuildWithCoordinateSourceYet() {
    Seed4JEngine.Seed4JEngineBuilder builder = Seed4JEngine.builder().sources(
      List.of(Seed4JDeclaredSource.coordinate("com.example:ext:1.0.0"))
    );

    assertThatThrownBy(builder::build).isInstanceOf(GeneratorException.class).hasMessageContaining("not supported yet");
  }

  @Test
  void shouldNotBuildWithoutSources() {
    Seed4JEngine.Seed4JEngineBuilder builder = Seed4JEngine.builder();
    List<Seed4JDeclaredSource> sources = List.of();

    assertThatThrownBy(() -> builder.sources(sources))
      .isExactlyInstanceOf(MissingMandatoryValueException.class)
      .hasMessageContaining("sources");
  }

  private Path moduleJar(String name) {
    return SourceJars.jar(
      folder,
      name,
      Map.of(PROVIDER, moduleProvider(PROVIDER, "loaded-module")),
      Map.ofEntries(services(Seed4JModuleResourceProvider.class, PROVIDER))
    );
  }

  private Path templateModuleJar() {
    return SourceJars.jar(folder, "loaded.jar", templateModuleSources(), templateModuleResources());
  }

  private static Map<String, String> templateModuleSources() {
    return Map.of(
      "com.example.loaded.NotYetLoaded",
      "package com.example.loaded; public class NotYetLoaded {}",
      PROVIDER,
      """
      package com.example.loaded;

      import static com.seed4j.api.Seed4JModule.from;
      import static com.seed4j.api.Seed4JModule.moduleBuilder;
      import static com.seed4j.api.Seed4JModule.to;

      import com.seed4j.api.resource.Seed4JModuleRank;
      import com.seed4j.api.resource.Seed4JModuleResource;
      import com.seed4j.api.resource.Seed4JModuleResourceProvider;
      import com.seed4j.api.resource.Seed4JModuleServices;
      import com.seed4j.api.resource.Seed4JModuleSlugFactory;

      public class LoadedModuleResource implements Seed4JModuleResourceProvider {

        @Override
        public Seed4JModuleResource get(Seed4JModuleServices services) {
          return Seed4JModuleResource.builder()
            .slug(new Seed4JModuleSlugFactory() {
              @Override
              public String get() {
                return "loaded-module";
              }

              @Override
              public Seed4JModuleRank rank() {
                return Seed4JModuleRank.RANK_D;
              }
            })
            .withoutProperties()
            .apiDoc("Loaded", "Loaded module")
            .standalone()
            .tags("loaded")
            .factory(properties ->
              moduleBuilder(properties).files().add(from("loaded/LOADED.md.mustache"), to("LOADED.md")).and().build()
            );
        }
      }
      """
    );
  }

  private static Map<String, String> templateModuleResources() {
    return Map.ofEntries(services(Seed4JModuleResourceProvider.class, PROVIDER), Map.entry(TEMPLATE, "Loaded from {{baseName}}\n"));
  }

  private static Seed4JModuleProperties properties(Path project) {
    return new Seed4JModuleProperties(project.toString(), false, Map.of("baseName", "myapp"));
  }
}
