package com.seed4j.server.module.infrastructure.primary;

import com.seed4j.engine.Seed4JEngine;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(Seed4JEngineProperties.class)
class Seed4JEngineConfiguration {

  @Bean
  Seed4JEngine seed4JEngine(Seed4JEngineProperties properties, ApplicationEventPublisher events) {
    return Seed4JEngine.builder()
      .hiddenModules(properties.hiddenModules())
      .eventsListener(new SpringSeed4JModuleEvents(events))
      .presetFolder(properties.presetFolder())
      .build();
  }
}
