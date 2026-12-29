package com.seed4j.engine.history;

import com.seed4j.engine.Seed4JModuleApplied;

public interface AppliedModulesHistory {
  /**
   * Record an applied module in the generated project history
   *
   * @param moduleApplied
   *          the module that has just been applied
   */
  void append(Seed4JModuleApplied moduleApplied);
}
