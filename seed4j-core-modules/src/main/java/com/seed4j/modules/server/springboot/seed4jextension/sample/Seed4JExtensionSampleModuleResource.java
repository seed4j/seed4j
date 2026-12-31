package com.seed4j.modules.server.springboot.seed4jextension.sample;

import static com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug.SEED4J_EXTENSION;
import static com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug.SEED4J_EXTENSION_SAMPLE;

import com.google.auto.service.AutoService;
import com.seed4j.api.resource.Seed4JModuleOrganization;
import com.seed4j.api.resource.Seed4JModulePropertiesDefinition;
import com.seed4j.api.resource.Seed4JModuleResource;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.seed4j.api.resource.Seed4JModuleServices;

@AutoService(Seed4JModuleResourceProvider.class)
public class Seed4JExtensionSampleModuleResource implements Seed4JModuleResourceProvider {

  @Override
  public Seed4JModuleResource get(Seed4JModuleServices services) {
    return Seed4JModuleResource.builder()
      .slug(SEED4J_EXTENSION_SAMPLE)
      .propertiesDefinition(Seed4JModulePropertiesDefinition.builder().addBasePackage().addProjectBaseName().addIndentation().build())
      .apiDoc("Seed4J", "Seed4J extension: sample module")
      .organization(Seed4JModuleOrganization.builder().addDependency(SEED4J_EXTENSION).build())
      .tags("server")
      .factory(new Seed4JExtensionSampleModuleFactory()::buildModule);
  }
}
