package com.seed4j.api.javaproperties;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import java.util.*;

public final class Seed4JModuleSpringFactories {

  private final Map<PropertyKey, PropertyValue> factories;

  private Seed4JModuleSpringFactories(Seed4JModuleSpringFactoriesBuilder builder) {
    factories = Collections.unmodifiableMap(new LinkedHashMap<>(builder.factories));
  }

  public static Seed4JModuleSpringFactoriesBuilder builder(Seed4JModule.Seed4JModuleBuilder module) {
    return new Seed4JModuleSpringFactoriesBuilder(module);
  }

  public Map<PropertyKey, PropertyValue> factories() {
    return factories;
  }

  public static final class Seed4JModuleSpringFactoriesBuilder {

    private final Seed4JModule.Seed4JModuleBuilder module;
    private final Map<PropertyKey, PropertyValue> factories = new HashMap<>();

    private Seed4JModuleSpringFactoriesBuilder(Seed4JModule.Seed4JModuleBuilder module) {
      Assert.notNull("module", module);

      this.module = module;
    }

    public Seed4JModuleSpringFactoriesBuilder append(PropertyKey key, PropertyValue value) {
      Assert.notNull("key", key);
      Assert.notNull("value", value);

      factories.merge(key, value, PropertyValue::merge);

      return this;
    }

    public Seed4JModule.Seed4JModuleBuilder and() {
      return module;
    }

    public Seed4JModuleSpringFactories build() {
      return new Seed4JModuleSpringFactories(this);
    }
  }
}
