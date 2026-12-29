package com.seed4j.generator.server.documentation.jmolecules;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.javaDependency;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.javadependency.JavaDependencyScope.IMPORT;
import static com.seed4j.api.javadependency.JavaDependencyType.POM;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.javabuild.GroupId;
import com.seed4j.api.javadependency.JavaDependency;
import com.seed4j.api.properties.Seed4JModuleProperties;

class JMoleculesModuleFactory {

  private static final GroupId JMOLECULES_GROUP_ID = groupId("org.jmolecules");

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .javaDependencies()
        .addDependencyManagement(jMoleculesBomDependency())
        .addDependency(JMOLECULES_GROUP_ID, artifactId("jmolecules-ddd"))
        .addDependency(JMOLECULES_GROUP_ID, artifactId("jmolecules-hexagonal-architecture"))
        .addDependency(JMOLECULES_GROUP_ID, artifactId("jmolecules-events"))
        .and()
      .build();
    // @formatter:on
  }

  private JavaDependency jMoleculesBomDependency() {
    return javaDependency()
      .groupId(JMOLECULES_GROUP_ID)
      .artifactId("jmolecules-bom")
      .versionSlug("jmolecules-bom")
      .type(POM)
      .scope(IMPORT)
      .build();
  }
}
