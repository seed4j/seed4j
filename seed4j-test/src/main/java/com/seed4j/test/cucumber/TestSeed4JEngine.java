package com.seed4j.test.cucumber;

import com.seed4j.engine.Seed4JEngine;

/**
 * The engine of the Cucumber scenarios, built once with the module sources of the test classpath.
 */
final class TestSeed4JEngine {

  private static final Seed4JEngine ENGINE = Seed4JEngine.create();

  private TestSeed4JEngine() {}

  static Seed4JEngine engine() {
    return ENGINE;
  }
}
