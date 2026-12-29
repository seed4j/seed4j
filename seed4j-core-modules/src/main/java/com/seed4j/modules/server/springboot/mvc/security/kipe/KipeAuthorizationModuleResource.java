package com.seed4j.modules.server.springboot.mvc.security.kipe;

import com.google.auto.service.AutoService;
import com.seed4j.api.resource.Seed4JModuleOrganization;
import com.seed4j.api.resource.Seed4JModulePropertiesDefinition;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.seed4j.api.resource.Seed4JModuleServices;
import com.seed4j.modules.shared.slug.Seed4JCoreFeatureSlug;
import com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug;

@AutoService(Seed4JModuleResourceProvider.class)
public class KipeAuthorizationModuleResource implements Seed4JModuleResourceProvider {

  @Override
  public Seed4JModuleResource get(Seed4JModuleServices services) {
    return Seed4JModuleResource.builder()
      .slug(Seed4JCoreModuleSlug.KIPE_AUTHORIZATION)
      .propertiesDefinition(Seed4JModulePropertiesDefinition.builder().addBasePackage().addProjectName().build())
      .apiDoc("Spring Boot - MVC - Security", "Ease authorization matrices definition")
      .organization(Seed4JModuleOrganization.builder().addDependency(Seed4JCoreFeatureSlug.AUTHENTICATION).build())
      .tags("server", "spring", "spring-boot", "authentication")
      .factory(new KipeAuthorizationModuleFactory()::buildModule);
  }
}
