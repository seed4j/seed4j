package com.seed4j.server.module.infrastructure.primary;

import com.seed4j.api.error.Assert;
import com.seed4j.engine.Seed4JModuleApplied;
import com.seed4j.engine.Seed4JModuleEvents;
import org.springframework.context.ApplicationEventPublisher;

class SpringSeed4JModuleEvents implements Seed4JModuleEvents {

  private final ApplicationEventPublisher events;

  SpringSeed4JModuleEvents(ApplicationEventPublisher events) {
    this.events = events;
  }

  @Override
  public void dispatch(Seed4JModuleApplied moduleApplied) {
    Assert.notNull("moduleApplied", moduleApplied);

    events.publishEvent(moduleApplied);
  }
}
