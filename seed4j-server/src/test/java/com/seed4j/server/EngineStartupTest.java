package com.seed4j.server;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.engine.Seed4JEngine;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Measures the time to build an engine with seed4j-core-modules and list its modules, the work of a seed4j-cli command
 * before applying a module (target: 500 ms, JVM without AOT cache). It only logs the durations: they depend on the
 * machine running the tests. Also an example of the engine used without Spring.
 */
@UnitTest
class EngineStartupTest {

  private static final Logger log = LoggerFactory.getLogger(EngineStartupTest.class);

  @Test
  void shouldStartEngineWithCoreModules() {
    Duration cold = startEngine();
    Duration warm = startEngine();

    log.info("Engine started in {} ms (first start in this JVM: {} ms), target: 500 ms", warm.toMillis(), cold.toMillis());
  }

  private static Duration startEngine() {
    long start = System.nanoTime();
    try (Seed4JEngine engine = Seed4JEngine.builder().sources(List.of(CoreModulesSource.declared())).build()) {
      assertThat(engine.modules().stream().count()).isGreaterThan(100);
    }

    return Duration.ofNanos(System.nanoTime() - start);
  }
}
