package com.seed4j.module.infrastructure.secondary;

import com.seed4j.module.domain.nodejs.NodeLazyPackagesInstaller;
import com.seed4j.module.domain.resource.Seed4JHiddenModules;
import com.seed4j.module.domain.resource.Seed4JModuleResource;
import com.seed4j.module.domain.resource.Seed4JModulesResources;
import com.seed4j.module.domain.source.Seed4JModuleSourceId;
import com.seed4j.module.infrastructure.secondary.source.Seed4JModuleSources;
import com.seed4j.module.infrastructure.secondary.source.Seed4JModuleSources.SourceContent;
import com.seed4j.module.infrastructure.secondary.source.Seed4JSourcesVersions;
import com.seed4j.module.infrastructure.secondary.source.SourceSeed4JModuleServices;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;

@Configuration
@ImportRuntimeHints(NativeHints.class)
@EnableConfigurationProperties(Seed4JHiddenResourcesProperties.class)
class Seed4JModulesResourcesConfiguration {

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
    Map<Seed4JModuleSourceId, List<Seed4JModuleResource>> resourcesBySource = new LinkedHashMap<>();
    sources.all().forEach(content -> resourcesBySource.put(content.source().id(), resources(content, versions, installer)));

    return new Seed4JModulesResources(
      resourcesBySource,
      new Seed4JHiddenModules(excludedResources.getSlugs(), excludedResources.getTags())
    );
  }

  private static List<Seed4JModuleResource> resources(
    SourceContent content,
    Seed4JSourcesVersions versions,
    NodeLazyPackagesInstaller installer
  ) {
    Seed4JModuleSourceId source = content.source().id();
    SourceSeed4JModuleServices services = new SourceSeed4JModuleServices(versions.docker(source), versions.node(source), installer);

    return content
      .modules()
      .stream()
      .map(provider -> provider.get(services))
      .toList();
  }
}
