package com.seed4j.engine.apply;

import com.seed4j.engine.Seed4JModuleApplied;
import com.seed4j.engine.catalog.Seed4JLandscape;
import com.seed4j.engine.catalog.Seed4JModulesResources;

public interface Seed4JModulesRepository {
  Seed4JModulesResources resources();

  Seed4JLandscape landscape();

  /**
   * Perform updates to target project
   * Side effect: Write files to filesystem
   * @param changes to be written
   *
   */
  void apply(Seed4JModuleChanges changes);

  void applied(Seed4JModuleApplied moduleApplied);
}
