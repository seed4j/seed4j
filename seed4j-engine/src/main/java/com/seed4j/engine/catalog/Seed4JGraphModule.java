package com.seed4j.engine.catalog;

import static org.apache.commons.lang3.builder.ToStringStyle.SHORT_PREFIX_STYLE;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.api.Seed4JSlug;
import com.seed4j.api.error.Assert;
import com.seed4j.api.moduledependency.Seed4JLandscapeDependency;
import com.seed4j.api.resource.Seed4JModuleOperation;
import com.seed4j.api.resource.Seed4JModulePropertiesDefinition;
import com.seed4j.api.resource.Seed4JModuleRank;
import com.seed4j.engine.shared.ExcludeFromGeneratedCodeCoverage;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.jspecify.annotations.Nullable;

public final class Seed4JGraphModule implements Seed4JGraphElement {

  private final Seed4JModuleSlug module;
  private final Seed4JModuleOperation operation;
  private final Seed4JModulePropertiesDefinition propertiesDefinition;
  private final Seed4JModuleRank rank;
  private final Optional<Seed4JGraphDependencies> dependencies;

  private Seed4JGraphModule(Seed4JGraphModuleBuilder builder) {
    Assert.notNull("module", builder.module);
    Assert.notNull("operation", builder.operation);
    Assert.notNull("propertiesDefinition", builder.propertiesDefinition);
    Assert.notNull("rank", builder.rank);

    module = builder.module;
    operation = builder.operation;
    propertiesDefinition = builder.propertiesDefinition;
    dependencies = Seed4JGraphDependencies.of(builder.dependencies);
    rank = builder.rank;
  }

  public static Seed4JGraphModuleSlugBuilder builder() {
    return new Seed4JGraphModuleBuilder();
  }

  @Override
  public Seed4JModuleSlug slug() {
    return module;
  }

  public Seed4JModuleOperation operation() {
    return operation;
  }

  public Seed4JModulePropertiesDefinition propertiesDefinition() {
    return propertiesDefinition;
  }

  public Seed4JModuleRank rank() {
    return rank;
  }

  @Override
  public Optional<Seed4JGraphDependencies> dependencies() {
    return dependencies;
  }

  @Override
  public Stream<Seed4JGraphModule> allModules() {
    return Stream.of(this);
  }

  @Override
  public Stream<Seed4JSlug> slugs() {
    return Stream.of(slug());
  }

  @Override
  @ExcludeFromGeneratedCodeCoverage
  public int hashCode() {
    return new HashCodeBuilder().append(module).hashCode();
  }

  @Override
  @ExcludeFromGeneratedCodeCoverage
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }

    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }

    Seed4JGraphModule other = (Seed4JGraphModule) obj;

    return new EqualsBuilder().append(module, other.module).isEquals();
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this, SHORT_PREFIX_STYLE)
      .append("module", module)
      .append("operation", operation)
      .append("propertiesDefinition", propertiesDefinition)
      .append("dependencies", dependencies)
      .append("rank", rank)
      .build();
  }

  private static final class Seed4JGraphModuleBuilder
    implements
      Seed4JGraphModuleSlugBuilder,
      Seed4JGraphModuleOperationBuilder,
      Seed4JGraphModulePropertiesDefinitionBuilder,
      Seed4JGraphModuleOptionalBuilder
  {

    private @Nullable Seed4JModuleSlug module;
    private @Nullable Seed4JModuleOperation operation;
    private @Nullable Collection<? extends Seed4JLandscapeDependency> dependencies;
    private @Nullable Seed4JModulePropertiesDefinition propertiesDefinition;
    private @Nullable Seed4JModuleRank rank;

    @Override
    public Seed4JGraphModuleOperationBuilder module(Seed4JModuleSlug module) {
      this.module = module;

      return this;
    }

    @Override
    public Seed4JGraphModulePropertiesDefinitionBuilder operation(Seed4JModuleOperation operation) {
      this.operation = operation;

      return this;
    }

    @Override
    public Seed4JGraphModuleOptionalBuilder propertiesDefinition(Seed4JModulePropertiesDefinition propertiesDefinition) {
      this.propertiesDefinition = propertiesDefinition;

      return this;
    }

    @Override
    public Seed4JGraphModuleOptionalBuilder rank(Seed4JModuleRank rank) {
      this.rank = rank;

      return this;
    }

    @Override
    public Seed4JGraphModule dependencies(Collection<? extends Seed4JLandscapeDependency> dependencies) {
      this.dependencies = dependencies;

      return new Seed4JGraphModule(this);
    }
  }

  public interface Seed4JGraphModuleSlugBuilder {
    Seed4JGraphModuleOperationBuilder module(Seed4JModuleSlug module);

    default Seed4JGraphModuleOperationBuilder module(String module) {
      return module(new Seed4JModuleSlug(module));
    }
  }

  public interface Seed4JGraphModuleOperationBuilder {
    Seed4JGraphModulePropertiesDefinitionBuilder operation(Seed4JModuleOperation operation);

    default Seed4JGraphModulePropertiesDefinitionBuilder operation(String operation) {
      return operation(new Seed4JModuleOperation(operation));
    }
  }

  public interface Seed4JGraphModulePropertiesDefinitionBuilder {
    Seed4JGraphModuleOptionalBuilder propertiesDefinition(Seed4JModulePropertiesDefinition propertiesDefinition);
  }

  public interface Seed4JGraphModuleOptionalBuilder {
    Seed4JGraphModuleOptionalBuilder rank(Seed4JModuleRank rank);

    Seed4JGraphModule dependencies(Collection<? extends Seed4JLandscapeDependency> dependencies);

    default Seed4JGraphModule withoutDependencies() {
      return dependencies(List.of());
    }
  }
}
