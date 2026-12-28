package com.seed4j.module.infrastructure.secondary;

import com.seed4j.engine.Seed4JEngine;
import com.seed4j.module.domain.Seed4JModuleEvents;
import com.seed4j.module.domain.nodejs.NodeLazyPackagesInstaller;
import com.seed4j.module.domain.resource.Seed4JHiddenModules;
import com.seed4j.module.domain.resource.Seed4JModulesResources;
import com.seed4j.module.infrastructure.secondary.source.Seed4JModuleSources;
import com.seed4j.module.infrastructure.secondary.source.Seed4JSourcesVersions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;

@Configuration
@ImportRuntimeHints(NativeHints.class)
@EnableConfigurationProperties(Seed4JHiddenResourcesProperties.class)
class Seed4JModulesResourcesConfiguration {

  @Bean
  Seed4JEngine seed4JEngine(
    Seed4JHiddenResourcesProperties hiddenResources,
    Seed4JModuleEvents events,
    @Value("${seed4j.preset-folder:presets}") String presetFolder
  ) {
    return Seed4JEngine.builder()
      .hiddenModules(new Seed4JHiddenModules(hiddenResources.getSlugs(), hiddenResources.getTags()))
      .eventsListener(events)
      .presetFolder(presetFolder)
      .build();
  }

  @Bean
  Seed4JModuleSources seed4JModuleSources() {
    return Seed4JModuleSources.load(Thread.currentThread().getContextClassLoader());
  }

  @Bean
  Seed4JSourcesVersions seed4JSourcesVersions(Seed4JModuleSources sources) {
    return new Seed4JSourcesVersions(sources);
  }

  @Bean
  Seed4JModulesResources seed4JModulesResources(
    Seed4JHiddenResourcesProperties excludedResources,
    Seed4JModuleSources sources,
    Seed4JSourcesVersions versions,
    NodeLazyPackagesInstaller installer
  ) {
    return sources.resources(versions, new Seed4JHiddenModules(excludedResources.getSlugs(), excludedResources.getTags()), installer);
  }
}
