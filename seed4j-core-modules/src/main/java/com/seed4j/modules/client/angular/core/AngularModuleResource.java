package com.seed4j.modules.client.angular.core;

import static com.seed4j.modules.shared.slug.Seed4JCoreFeatureSlug.CLIENT_CORE;
import static com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug.ANGULAR_CORE;
import static com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug.INIT;
import static com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug.PRETTIER;

import com.google.auto.service.AutoService;
import com.seed4j.api.resource.Seed4JModuleOrganization;
import com.seed4j.api.resource.Seed4JModulePropertiesDefinition;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.seed4j.api.resource.Seed4JModuleServices;

@AutoService(Seed4JModuleResourceProvider.class)
public class AngularModuleResource implements Seed4JModuleResourceProvider {

  @Override
  public Seed4JModuleResource get(Seed4JModuleServices services) {
    return Seed4JModuleResource.builder()
      .slug(ANGULAR_CORE)
      .propertiesDefinition(
        Seed4JModulePropertiesDefinition.builder().addBasePackage().addProjectBaseName().addProjectName().addNodePackageManager().build()
      )
      .apiDoc("Frontend - Angular", "Add Angular + Angular CLI")
      .organization(Seed4JModuleOrganization.builder().feature(CLIENT_CORE).addDependency(INIT).addDependency(PRETTIER).build())
      .tags("client", "angular")
      .factory(new AngularModuleFactory(services)::buildModule);
  }
}
