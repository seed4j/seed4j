package com.seed4j.engine;

import static com.seed4j.engine.TemplateModuleJars.moduleJar;
import static com.seed4j.engine.TemplateModuleJars.properties;
import static com.seed4j.engine.TemplateModuleJars.templateModuleJar;
import static com.seed4j.engine.TemplateModuleJars.templateModuleResources;
import static com.seed4j.engine.TemplateModuleJars.templateModuleSources;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.error.GeneratorException;
import com.seed4j.api.error.MissingMandatoryValueException;
import com.seed4j.engine.source.SourceJars;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class LoadedSourcesEngineTest {

  @TempDir
  private Path folder;

  @Test
  void shouldListModulesOfLoadedSources() {
    try (
      Seed4JEngine engine = Seed4JEngine.builder()
        .sources(List.of(Seed4JDeclaredSource.path(templateModuleJar(folder, "loaded.jar"), List.of())))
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
      .sources(List.of(Seed4JDeclaredSource.path(templateModuleJar(folder, "loaded.jar"), List.of())))
      .build();
    ClassLoader loader = engine.modules().get(new Seed4JModuleSlug("loaded-module")).factory().getClass().getClassLoader();

    engine.close();

    assertThatThrownBy(() -> loader.loadClass("com.example.loaded.NotYetLoaded")).isInstanceOf(ClassNotFoundException.class);
  }

  @Test
  void shouldApplyModuleWithTemplateOfItsSource(@TempDir Path project) throws IOException {
    try (
      Seed4JEngine engine = Seed4JEngine.builder()
        .sources(List.of(Seed4JDeclaredSource.path(templateModuleJar(folder, "loaded.jar"), List.of())))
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
    Path first = moduleJar(folder, "first.jar");
    Path second = moduleJar(folder, "second.jar");
    Seed4JEngine.Seed4JEngineBuilder builder = Seed4JEngine.builder().sources(
      List.of(Seed4JDeclaredSource.path(first, List.of()), Seed4JDeclaredSource.path(second, List.of()))
    );

    assertThatThrownBy(builder::build)
      .isInstanceOfSatisfying(GeneratorException.class, exception -> assertThat(exception.key().get()).isEqualTo("duplicated-slug"))
      .hasMessageContaining("first.jar")
      .hasMessageContaining("second.jar");
  }

  @Test
  void shouldNotBuildWithoutSources() {
    Seed4JEngine.Seed4JEngineBuilder builder = Seed4JEngine.builder();
    List<Seed4JDeclaredSource> sources = List.of();

    assertThatThrownBy(() -> builder.sources(sources))
      .isExactlyInstanceOf(MissingMandatoryValueException.class)
      .hasMessageContaining("sources");
  }
}
