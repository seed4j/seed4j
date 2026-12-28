package com.seed4j.module.infrastructure.primary;

import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.UnitTest;
import com.seed4j.module.domain.Seed4JModuleApplied;
import com.seed4j.module.domain.Seed4JModuleSlug;
import com.seed4j.module.domain.Seed4JModulesFixture;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.ApplicationListener;
import org.springframework.context.PayloadApplicationEvent;

@UnitTest
class SpringSeed4JModuleEventsTest {

  @Test
  void shouldPublishAppliedModulesAsSpringEvents() {
    List<Object> received = new ArrayList<>();
    Seed4JModuleApplied moduleApplied = new Seed4JModuleApplied(
      new Seed4JModuleSlug("init"),
      Seed4JModulesFixture.testModuleProperties(),
      Instant.now()
    );

    new ApplicationContextRunner()
      .withBean(
        ApplicationListener.class,
        () -> (ApplicationListener<PayloadApplicationEvent<?>>) event -> received.add(event.getPayload())
      )
      .run(context -> new SpringSeed4JModuleEvents(context).dispatch(moduleApplied));

    assertThat(received).containsExactly(moduleApplied);
  }
}
