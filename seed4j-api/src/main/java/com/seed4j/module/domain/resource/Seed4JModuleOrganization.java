package com.seed4j.module.domain.resource;

import static org.apache.commons.lang3.builder.ToStringStyle.*;

import com.seed4j.module.domain.Seed4JFeatureSlug;
import com.seed4j.module.domain.Seed4JModuleSlug;
import com.seed4j.module.domain.landscape.Seed4JFeatureDependency;
import com.seed4j.module.domain.landscape.Seed4JLandscapeDependency;
import com.seed4j.module.domain.landscape.Seed4JModuleDependency;
import com.seed4j.shared.error.domain.Assert;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import org.apache.commons.lang3.builder.ToStringBuilder;

public final class Seed4JModuleOrganization {

  public static final Seed4JModuleOrganization STANDALONE = builder().build();

  /**
   * @deprecated declare the dependency of the module instead: {@code builder().addDependency(SPRING_BOOT).build()}
   */
  @Deprecated(since = "2.3.0", forRemoval = true)
  public static final Seed4JModuleOrganization SPRINGBOOT_DEPENDENCY = builder().addDependency(new Seed4JModuleSlug("spring-boot")).build();

  private final Optional<Seed4JFeatureSlug> feature;
  private final Collection<Seed4JLandscapeDependency> dependencies;

  private Seed4JModuleOrganization(Seed4JModuleOrganizationBuilder builder) {
    feature = builder.feature;
    dependencies = builder.dependencies;
  }

  public static Seed4JModuleOrganizationBuilder builder() {
    return new Seed4JModuleOrganizationBuilder();
  }

  public Optional<Seed4JFeatureSlug> feature() {
    return feature;
  }

  public Collection<Seed4JLandscapeDependency> dependencies() {
    return dependencies;
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this, SHORT_PREFIX_STYLE)
      .append("feature", feature.map(Seed4JFeatureSlug::get).orElse(""))
      .append("dependencies", dependencies)
      .build();
  }

  public static class Seed4JModuleOrganizationBuilder {

    private final Collection<Seed4JLandscapeDependency> dependencies = new ArrayList<>();
    private Optional<Seed4JFeatureSlug> feature = Optional.empty();

    public Seed4JModuleOrganizationBuilder feature(Seed4JFeatureSlugFactory featureFactory) {
      Assert.notNull("featureFactory", featureFactory);

      this.feature = featureFactory.build();

      return this;
    }

    public Seed4JModuleOrganizationBuilder addDependency(Seed4JModuleSlugFactory module) {
      Assert.notNull("module", module);

      return addDependency(module.build());
    }

    /**
     * Depends on a module by its slug, for example a module of another extension or of seed4j-core-modules.
     *
     * @param moduleSlug
     *          slug of the module this module depends on
     */
    public Seed4JModuleOrganizationBuilder addDependency(String moduleSlug) {
      return addDependency(new Seed4JModuleSlug(moduleSlug));
    }

    private Seed4JModuleOrganizationBuilder addDependency(Seed4JModuleSlug module) {
      dependencies.add(new Seed4JModuleDependency(module));

      return this;
    }

    public Seed4JModuleOrganizationBuilder addDependency(Seed4JFeatureSlugFactory featureFactory) {
      Assert.notNull("featureFactory", featureFactory);

      featureFactory.build().map(Seed4JFeatureDependency::new).ifPresent(dependencies::add);

      return this;
    }

    public Seed4JModuleOrganization build() {
      return new Seed4JModuleOrganization(this);
    }
  }
}
