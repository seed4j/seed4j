package com.seed4j.engine;

import static com.seed4j.engine.catalog.Seed4JModulesResourceFixture.defaultModuleResourceBuilder;

import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.seed4j.api.resource.Seed4JModuleServices;

public class HiddenDependentTestModuleResourceProvider implements Seed4JModuleResourceProvider {

  @Override
  public Seed4JModuleResource get(Seed4JModuleServices services) {
    return defaultModuleResourceBuilder().slug("hidden-dependent-module").moduleDependency("hidden-module").build();
  }
}
