package com.seed4j.modules.server.springboot.springcloud.consul;

import static com.seed4j.modules.shared.slug.Seed4JCoreFeatureSlug.SERVICE_DISCOVERY;
import static com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug.CONSUL;
import static com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug.SPRING_BOOT_ACTUATOR;

import com.google.auto.service.AutoService;
import com.seed4j.api.resource.Seed4JModuleOrganization;
import com.seed4j.api.resource.Seed4JModulePropertiesDefinition;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.seed4j.api.resource.Seed4JModuleServices;

@AutoService(Seed4JModuleResourceProvider.class)
public class ConsulModuleResource implements Seed4JModuleResourceProvider {

  @Override
  public Seed4JModuleResource get(Seed4JModuleServices services) {
    return Seed4JModuleResource.builder()
      .slug(CONSUL)
      .propertiesDefinition(Seed4JModulePropertiesDefinition.builder().addProjectBaseName().build())
      .apiDoc("Spring Boot - Spring Cloud", "Add Spring Cloud Consul config and discovery")
      .organization(Seed4JModuleOrganization.builder().feature(SERVICE_DISCOVERY).addDependency(SPRING_BOOT_ACTUATOR).build())
      .tags("server", "spring", "spring-boot", "cloud")
      .factory(new ConsulModuleFactory(services)::buildModule);
  }
}
