package com.seed4j.module.domain.resource;

import static com.seed4j.api.resource.Seed4JModulePropertyDefinition.mandatoryBooleanProperty;
import static com.seed4j.api.resource.Seed4JModulePropertyDefinition.mandatoryIntegerProperty;
import static com.seed4j.api.resource.Seed4JModulePropertyDefinition.optionalBooleanProperty;
import static com.seed4j.api.resource.Seed4JModulePropertyDefinition.optionalStringProperty;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.Seed4JModuleFactory;
import com.seed4j.api.resource.Seed4JFeatureSlugFactory;
import com.seed4j.api.resource.Seed4JModuleOrganization;
import com.seed4j.api.resource.Seed4JModuleOrganization.Seed4JModuleOrganizationBuilder;
import com.seed4j.api.resource.Seed4JModulePropertiesDefinition;
import com.seed4j.api.resource.Seed4JModuleRank;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.api.resource.Seed4JModuleSlugFactory;
import com.seed4j.api.resource.Seed4JModuleTags;
import com.seed4j.api.resource.Seed4JModuleTags.Seed4JModuleTagsBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public final class Seed4JModulesResourceFixture {

  private Seed4JModulesResourceFixture() {}

  public static Seed4JModulesResources moduleResources() {
    return new Seed4JModulesResources(moduleResourcesCollection(), emptyHiddenModules());
  }

  public static Collection<Seed4JModuleResource> moduleResourcesCollection() {
    return List.of(
      defaultModuleResource(),
      defaultModuleResourceBuilder().slug("another-module").tags(new Seed4JModuleTagsBuilder().add("tag2").build()).build(),
      defaultModuleResourceBuilder()
        .slug("yet-another-module")
        .group("Another group")
        .operation("Another operation")
        .tags(new Seed4JModuleTagsBuilder().add("tag3").build())
        .build()
    );
  }

  public static Collection<Seed4JModuleResource> moduleNestedResourcesCollection() {
    return List.of(
      defaultModuleResource(),
      defaultModuleResourceBuilder().slug("module-a").build(),
      defaultModuleResourceBuilder().slug("module-b").moduleDependency("module-a").build(),
      defaultModuleResourceBuilder().slug("module-c").moduleDependency("module-b").build()
    );
  }

  public static Collection<Seed4JModuleResource> moduleNestedModuleAndFeatureResourcesCollection() {
    return List.of(
      defaultModuleResource(),
      defaultModuleResourceBuilder().slug("module-a").build(),
      defaultModuleResourceBuilder().slug("module-b").moduleDependency("module-a").build(),
      defaultModuleResourceBuilder().slug("module-c").moduleDependency("module-b").build(),
      defaultModuleResourceBuilder().feature("client-core").slug("module-d").moduleDependency("module-b").build(),
      defaultModuleResourceBuilder().feature("client-core").slug("module-e").moduleDependency("module-b").build(),
      defaultModuleResourceBuilder().feature("e2e-tests").slug("module-f").featureDependency("client-core").build()
    );
  }

  public static Collection<Seed4JModuleResource> moduleNestedFeatureResourcesCollection() {
    return List.of(
      defaultModuleResource(),
      defaultModuleResourceBuilder().slug("module-a").build(),
      defaultModuleResourceBuilder().slug("module-b").moduleDependency("module-a").build(),
      defaultModuleResourceBuilder().slug("module-c").moduleDependency("module-b").build(),
      defaultModuleResourceBuilder().feature("client-core").slug("module-d").moduleDependency("module-b").build(),
      defaultModuleResourceBuilder().feature("client-core").slug("module-e").moduleDependency("module-b").build(),
      defaultModuleResourceBuilder().feature("e2e-tests").slug("module-f").featureDependency("client-core").build(),
      defaultModuleResourceBuilder().feature("e2e-tests-detail").slug("module-g").featureDependency("e2e-tests").build()
    );
  }

  public static Seed4JModuleResource defaultModuleResource() {
    return defaultModuleResourceBuilder().build();
  }

  public static Seed4JTestModuleResourceBuilder defaultModuleResourceBuilder() {
    return new Seed4JTestModuleResourceBuilder()
      .slug("slug")
      .operation("operation")
      .tags(Seed4JModuleTags.builder().add("tag1").build())
      .factory(properties -> Seed4JModule.moduleBuilder(properties).build());
  }

  public static Seed4JHiddenModules emptyHiddenModules() {
    return new Seed4JHiddenModules(List.of(), List.of());
  }

  public static Seed4JModulePropertiesDefinition propertiesDefinition() {
    return Seed4JModulePropertiesDefinition.builder()
      .addBasePackage()
      .addIndentation()
      .addProjectName()
      .addProjectBaseName()
      .add(optionalStringProperty("optionalString").build())
      .add(mandatoryIntegerProperty("mandatoryInteger").build())
      .add(mandatoryBooleanProperty("mandatoryBoolean").build())
      .add(optionalBooleanProperty("optionalBoolean").build())
      .build();
  }

  public static final class Seed4JTestModuleResourceBuilder {

    private String slug = "default-slug";

    private Seed4JModuleRank rank = Seed4JModuleRank.RANK_D;
    private String group = "Default group";
    private String operation = "Default operation";
    private Seed4JModuleFactory factory = properties -> Seed4JModule.moduleBuilder(properties).build();
    private Seed4JModuleTags tags = Seed4JModuleTags.builder().build();
    private Optional<String> feature = Optional.empty();

    private final Collection<Seed4JModuleSlugFactory> moduleDependencies = new ArrayList<>();
    private final Collection<Seed4JFeatureSlugFactory> featureDependencies = new ArrayList<>();

    private Seed4JTestModuleResourceBuilder() {}

    public Seed4JTestModuleResourceBuilder slug(String slug) {
      this.slug = slug;

      return this;
    }

    public Seed4JTestModuleResourceBuilder rank(Seed4JModuleRank rank) {
      this.rank = rank;

      return this;
    }

    public Seed4JTestModuleResourceBuilder group(String group) {
      this.group = group;

      return this;
    }

    public Seed4JTestModuleResourceBuilder operation(String operation) {
      this.operation = operation;

      return this;
    }

    public Seed4JTestModuleResourceBuilder factory(Seed4JModuleFactory factory) {
      this.factory = factory;

      return this;
    }

    public Seed4JTestModuleResourceBuilder feature(String feature) {
      this.feature = Optional.of(feature);

      return this;
    }

    public Seed4JTestModuleResourceBuilder moduleDependency(String module) {
      moduleDependencies.add(new FakeSeed4JModuleSlugFactory(module, Seed4JModuleRank.RANK_D));

      return this;
    }

    public Seed4JTestModuleResourceBuilder featureDependency(String feature) {
      featureDependencies.add(() -> feature);

      return this;
    }

    public Seed4JTestModuleResourceBuilder tags(Seed4JModuleTags tags) {
      this.tags = tags;

      return this;
    }

    public Seed4JModuleResource build() {
      return Seed4JModuleResource.builder()
        .slug(new FakeSeed4JModuleSlugFactory(slug, rank))
        .propertiesDefinition(propertiesDefinition())
        .apiDoc(group, operation)
        .organization(buildOrganization())
        .tags(tags)
        .factory(factory);
    }

    private Seed4JModuleOrganization buildOrganization() {
      Seed4JModuleOrganizationBuilder builder = Seed4JModuleOrganization.builder();

      feature.ifPresent(feat -> builder.feature(() -> feat));
      moduleDependencies.forEach(builder::addDependency);
      featureDependencies.forEach(builder::addDependency);

      return builder.build();
    }
  }
}
