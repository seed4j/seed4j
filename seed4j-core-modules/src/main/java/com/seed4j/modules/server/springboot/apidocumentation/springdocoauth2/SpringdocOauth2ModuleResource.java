package com.seed4j.modules.server.springboot.apidocumentation.springdocoauth2;

import static com.seed4j.modules.shared.slug.Seed4JCoreFeatureSlug.AUTHENTICATION_SPRINGDOC;
import static com.seed4j.modules.shared.slug.Seed4JCoreFeatureSlug.SPRINGDOC;
import static com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug.SPRINGDOC_OAUTH_2;
import static com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug.SPRING_BOOT_OAUTH_2;

import com.google.auto.service.AutoService;
import com.seed4j.api.resource.Seed4JModuleOrganization;
import com.seed4j.api.resource.Seed4JModulePropertiesDefinition;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.seed4j.api.resource.Seed4JModuleServices;

@AutoService(Seed4JModuleResourceProvider.class)
public class SpringdocOauth2ModuleResource implements Seed4JModuleResourceProvider {

  @Override
  public Seed4JModuleResource get(Seed4JModuleServices services) {
    return Seed4JModuleResource.builder()
      .slug(SPRINGDOC_OAUTH_2)
      .propertiesDefinition(
        Seed4JModulePropertiesDefinition.builder().addBasePackage().addIndentation().addSpringConfigurationFormat().build()
      )
      .apiDoc("Spring Boot - API Documentation", "Add OAuth2 authentication for springdoc")
      .organization(
        Seed4JModuleOrganization.builder()
          .feature(AUTHENTICATION_SPRINGDOC)
          .addDependency(SPRINGDOC)
          .addDependency(SPRING_BOOT_OAUTH_2)
          .build()
      )
      .tags("server", "swagger", "springdoc")
      .factory(new SpringdocOauth2ModuleFactory()::buildModule);
  }
}
