package com.seed4j.test.cucumber;

import com.seed4j.engine.Seed4JEngine;

/**
 * The engine of the Cucumber scenarios, built at the first scenario with the module sources of the test classpath.
 */
final class TestSeed4JEngine {

  private TestSeed4JEngine() {}

  static Seed4JEngine engine() {
    return EngineHolder.ENGINE;
  }

  private static final class EngineHolder {

    private static final Seed4JEngine ENGINE = Seed4JEngine.create();
  }
}
