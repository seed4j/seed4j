package com.seed4j.module.infrastructure.secondary;

import static com.seed4j.module.domain.resource.Seed4JModulesResourceFixture.defaultModuleResource;
import static com.seed4j.module.domain.resource.Seed4JModulesResourceFixture.defaultModuleResourceBuilder;
import static com.seed4j.module.domain.resource.Seed4JModulesResourceFixture.moduleNestedFeatureResourcesCollection;
import static com.seed4j.module.domain.resource.Seed4JModulesResourceFixture.moduleNestedModuleAndFeatureResourcesCollection;
import static com.seed4j.module.domain.resource.Seed4JModulesResourceFixture.moduleNestedResourcesCollection;
import static com.seed4j.module.domain.resource.Seed4JModulesResourceFixture.moduleResourcesCollection;
import static com.seed4j.module.infrastructure.secondary.source.SourceFolders.sourceWith;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import ch.qos.logback.classic.Level;
import com.seed4j.Logs;
import com.seed4j.LogsSpy;
import com.seed4j.LogsSpyExtension;
import com.seed4j.UnitTest;
import com.seed4j.module.domain.Seed4JModuleSlug;
import com.seed4j.module.domain.nodejs.NodeLazyPackagesInstaller;
import com.seed4j.module.domain.resource.Seed4JDependenciesVersions;
import com.seed4j.module.domain.resource.Seed4JModuleResource;
import com.seed4j.module.domain.resource.Seed4JModuleResourceProvider;
import com.seed4j.module.domain.resource.Seed4JModuleServices;
import com.seed4j.module.domain.resource.Seed4JModulesResources;
import com.seed4j.module.infrastructure.secondary.source.Seed4JModuleSource;
import com.seed4j.module.infrastructure.secondary.source.Seed4JModuleSources;
import com.seed4j.module.infrastructure.secondary.source.Seed4JModuleSources.SourceContent;
import com.seed4j.module.infrastructure.secondary.source.Seed4JSourcesVersions;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
@ExtendWith(LogsSpyExtension.class)
class Seed4JModulesResourcesConfigurationTest {

  private static final Seed4JModulesResourcesConfiguration configuration = new Seed4JModulesResourcesConfiguration();
  private static final NodeLazyPackagesInstaller installer = mock(NodeLazyPackagesInstaller.class);

  @Logs
  private LogsSpy logs;

  @Test
  void shouldGetAllResourcesWithoutHiddenResources() {
    Seed4JHiddenResourcesProperties hiddenResources = new Seed4JHiddenResourcesProperties();

    Seed4JModulesResources resources = seed4JModulesResources(hiddenResources, moduleResourcesCollection());

    assertThat(resources.stream()).usingRecursiveFieldByFieldElementComparator().containsExactlyElementsOf(moduleResourcesCollection());
  }

  @Test
  void shouldGetAllResourcesWithoutHiddenAndNestedDependenciesResources() {
    Seed4JHiddenResourcesProperties hiddenResources = new Seed4JHiddenResourcesProperties();
    hiddenResources.setSlugs(List.of("module-a"));

    Seed4JModulesResources resources = seed4JModulesResources(hiddenResources, moduleNestedResourcesCollection());

    assertThat(resources.stream()).usingRecursiveFieldByFieldElementComparator().containsExactly(defaultModuleResource());
    logs.shouldHave(Level.INFO, "The following modules are hidden: module-a, module-b, module-c.");
  }

  @Test
  void shouldGetAllResourcesWithoutHiddenAndNestedModuleAndFeatureDependenciesResources() {
    Seed4JHiddenResourcesProperties hiddenResources = new Seed4JHiddenResourcesProperties();
    hiddenResources.setSlugs(List.of("module-a"));

    Seed4JModulesResources resources = seed4JModulesResources(hiddenResources, moduleNestedModuleAndFeatureResourcesCollection());

    assertThat(resources.stream()).usingRecursiveFieldByFieldElementComparator().containsExactly(defaultModuleResource());
    logs.shouldHave(Level.INFO, "The following modules are hidden: module-a, module-b, module-c, module-d, module-e, module-f.");
  }

  @Test
  void shouldGetAllResourcesKeepingFeatureDependentOnesWhenOnlySlugIsHidden() {
    Seed4JHiddenResourcesProperties hiddenResources = new Seed4JHiddenResourcesProperties();
    hiddenResources.setSlugs(List.of("module-d"));
    List<Seed4JModuleResource> expectedResources = expectedResourcesWhenOnlyModuleDIsHidden();

    Seed4JModulesResources resources = seed4JModulesResources(hiddenResources, moduleNestedFeatureResourcesCollection());

    assertThat(resources.stream()).usingRecursiveFieldByFieldElementComparator().containsExactlyElementsOf(expectedResources);
    logs.shouldHave(Level.INFO, "The following modules are hidden: module-d.");
  }

  @Test
  void shouldHideFeatureDependentResourcesTransitivelyWhenAllBaseFeatureModulesAreHidden() {
    Seed4JHiddenResourcesProperties hiddenResources = new Seed4JHiddenResourcesProperties();
    hiddenResources.setSlugs(List.of("module-d", "module-e"));
    List<Seed4JModuleResource> expectedResources = expectedResourcesWhenClientCoreIsHidden();

    Seed4JModulesResources resources = seed4JModulesResources(hiddenResources, moduleNestedFeatureResourcesCollection());

    assertThat(resources.stream()).usingRecursiveFieldByFieldElementComparator().containsExactlyElementsOf(expectedResources);
    logs.shouldHave(Level.INFO, "The following modules are hidden: module-d, module-e, module-f, module-g.");
  }

  @Test
  void shouldHideResourcesBySlugs() {
    Seed4JHiddenResourcesProperties hiddenResources = new Seed4JHiddenResourcesProperties();
    hiddenResources.setSlugs(List.of("another-module", "yet-another-module"));

    Seed4JModulesResources resources = seed4JModulesResources(hiddenResources, moduleResourcesCollection());

    assertThat(resources.stream()).usingRecursiveFieldByFieldElementComparator().containsExactly(defaultModuleResource());
  }

  @Test
  void shouldHideResourcesByTags() {
    Seed4JHiddenResourcesProperties hiddenResources = new Seed4JHiddenResourcesProperties();
    hiddenResources.setTags(List.of("tag2", "tag3"));

    Seed4JModulesResources resources = seed4JModulesResources(hiddenResources, moduleResourcesCollection());

    assertThat(resources.stream()).usingRecursiveFieldByFieldElementComparator().containsExactly(defaultModuleResource());
  }

  @Test
  void shouldKnowSourceOfProvidedModules(@TempDir Path core, @TempDir Path extension) {
    Seed4JModuleSource coreSource = sourceWith(core);
    Seed4JModuleSource extensionSource = sourceWith(extension);
    Seed4JModuleSources sources = Seed4JModuleSources.of(
      List.of(
        new SourceContent(coreSource, List.of(_ -> defaultModuleResource()), List.of()),
        new SourceContent(extensionSource, List.of(_ -> defaultModuleResourceBuilder().slug("provided-module").build()), List.of())
      )
    );

    Seed4JModulesResources resources = seed4JModulesResources(new Seed4JHiddenResourcesProperties(), sources);

    assertThat(resources.source(defaultModuleResource().slug())).isEqualTo(coreSource.id());
    assertThat(resources.source(new Seed4JModuleSlug("provided-module"))).isEqualTo(extensionSource.id());
  }

  @Test
  void shouldGiveProviderServicesOfItsSource(@TempDir Path core, @TempDir Path extension) {
    List<Seed4JModuleServices> receivedServices = new ArrayList<>();
    Seed4JModuleResourceProvider capturing = providedServices -> {
      receivedServices.add(providedServices);
      return defaultModuleResourceBuilder().slug("provided-module").build();
    };
    Seed4JModuleSources sources = Seed4JModuleSources.of(
      List.of(
        new SourceContent(
          sourceWith(core, "/generator/dependencies/Dockerfile", "FROM postgres:17.0\n"),
          List.of(_ -> defaultModuleResource()),
          List.of(() -> Seed4JDependenciesVersions.builder().docker("/generator/dependencies/Dockerfile").build())
        ),
        new SourceContent(
          sourceWith(extension, "/extension/Dockerfile", "FROM postgres:18.0\n"),
          List.of(capturing),
          List.of(() -> Seed4JDependenciesVersions.builder().docker("/extension/Dockerfile").build())
        )
      )
    );

    seed4JModulesResources(new Seed4JHiddenResourcesProperties(), sources);

    assertThat(receivedServices)
      .singleElement()
      .satisfies(services -> {
        assertThat(services.dockerImages().get("postgres").version().get()).isEqualTo("18.0");
        assertThat(services.nodeLazyPackagesInstaller()).isSameAs(installer);
      });
  }

  private static Seed4JModulesResources seed4JModulesResources(
    Seed4JHiddenResourcesProperties hiddenResources,
    Collection<Seed4JModuleResource> modulesResources
  ) {
    Seed4JModuleSources sources = Seed4JModuleSources.of(
      List.of(
        new SourceContent(
          Seed4JModuleSource.classpath(Seed4JModulesResourcesConfigurationTest.class.getClassLoader()),
          modulesResources
            .stream()
            .<Seed4JModuleResourceProvider>map(resource -> _ -> resource)
            .toList(),
          List.of()
        )
      )
    );

    return seed4JModulesResources(hiddenResources, sources);
  }

  private static Seed4JModulesResources seed4JModulesResources(
    Seed4JHiddenResourcesProperties hiddenResources,
    Seed4JModuleSources sources
  ) {
    return configuration.seed4JModulesResources(hiddenResources, sources, new Seed4JSourcesVersions(sources), installer);
  }

  private static List<Seed4JModuleResource> expectedResourcesWhenOnlyModuleDIsHidden() {
    return List.of(
      defaultModuleResource(),
      defaultModuleResourceBuilder().slug("module-a").build(),
      defaultModuleResourceBuilder().slug("module-b").moduleDependency("module-a").build(),
      defaultModuleResourceBuilder().slug("module-c").moduleDependency("module-b").build(),
      defaultModuleResourceBuilder().feature("client-core").slug("module-e").moduleDependency("module-b").build(),
      defaultModuleResourceBuilder().feature("e2e-tests").slug("module-f").featureDependency("client-core").build(),
      defaultModuleResourceBuilder().feature("e2e-tests-detail").slug("module-g").featureDependency("e2e-tests").build()
    );
  }

  private static List<Seed4JModuleResource> expectedResourcesWhenClientCoreIsHidden() {
    return List.of(
      defaultModuleResource(),
      defaultModuleResourceBuilder().slug("module-a").build(),
      defaultModuleResourceBuilder().slug("module-b").moduleDependency("module-a").build(),
      defaultModuleResourceBuilder().slug("module-c").moduleDependency("module-b").build()
    );
  }
}
