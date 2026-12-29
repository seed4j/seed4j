package com.seed4j.modules.server.springboot.database.neo4j;

import static com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug.NEO4J;
import static com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug.SPRING_BOOT;

import com.google.auto.service.AutoService;
import com.seed4j.api.resource.Seed4JModuleOrganization;
import com.seed4j.api.resource.Seed4JModulePropertiesDefinition;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.seed4j.api.resource.Seed4JModuleServices;

@AutoService(Seed4JModuleResourceProvider.class)
public class Neo4jModuleResource implements Seed4JModuleResourceProvider {

  @Override
  public Seed4JModuleResource get(Seed4JModuleServices services) {
    return Seed4JModuleResource.builder()
      .slug(NEO4J)
      .propertiesDefinition(
        Seed4JModulePropertiesDefinition.builder()
          .addBasePackage()
          .addIndentation()
          .addProjectBaseName()
          .addSpringConfigurationFormat()
          .build()
      )
      .apiDoc("Spring Boot - Database", "Add Neo4j drivers and dependencies, with testcontainers")
      .organization(Seed4JModuleOrganization.builder().addDependency(SPRING_BOOT).build())
      .tags("server", "spring", "spring-boot", "database")
      .factory(new Neo4jModuleFactory(services)::buildModule);
  }
}
