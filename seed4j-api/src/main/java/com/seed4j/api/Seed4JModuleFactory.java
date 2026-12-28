package com.seed4j.api;

import com.seed4j.api.properties.Seed4JModuleProperties;

@FunctionalInterface
public interface Seed4JModuleFactory {
  Seed4JModule create(Seed4JModuleProperties properties);
}
