package com.seed4j.modules.server.springboot.mvc.security.kipe;

import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.toSrcMainJava;
import static com.seed4j.api.Seed4JModule.toSrcTestJava;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentation;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JDestination;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.properties.Seed4JModuleProperties;

class KipeAuthorizationModuleFactory {

  private static final Seed4JSource SOURCE = from("server/springboot/mvc/security/kipe/authorization");
  private static final Seed4JSource MAIN_SOURCE = SOURCE.append("main");
  private static final Seed4JSource TEST_SOURCE = SOURCE.append("test");

  private static final String APPLICATION = "application";
  private static final String DOMAIN = "domain";
  private static final String KIPE_DESTINATION = "shared/kipe";

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    String baseName = properties.projectBaseName().capitalized();
    Seed4JDestination mainDestination = toSrcMainJava().append(properties.packagePath()).append(KIPE_DESTINATION);
    Seed4JDestination testDestination = toSrcTestJava().append(properties.packagePath()).append(KIPE_DESTINATION);

    // @formatter:off
    return moduleBuilder(properties)
      .context()
        .put("baseName", baseName)
        .and()
      .with(documentation(documentationTitle("Kipe authorization"), SOURCE.template("kipe-authorization.md")))
      .files()
        .add(MAIN_SOURCE.template("package-info.java"), mainDestination.append("package-info.java"))
        .nullMarkedJavaPackage(mainDestination.append(APPLICATION))
        .nullMarkedJavaPackage(mainDestination.append(DOMAIN))
        .add(MAIN_SOURCE.template("ApplicationAuthorizations.java"), mainDestination.append(APPLICATION).append(baseName + "Authorizations.java"))
        .batch(MAIN_SOURCE, mainDestination.append(DOMAIN))
          .addTemplate("Accesses.java")
          .addTemplate("Action.java")
          .addTemplate("Resource.java")
          .addTemplate("RolesAccesses.java")
          .and()
        .add(TEST_SOURCE.template("ApplicationAuthorizationsTest.java"), testDestination.append(APPLICATION).append(baseName + "AuthorizationsTest.java"))
        .add(TEST_SOURCE.template("TestAuthentications.java"), testDestination.append(APPLICATION).append("TestAuthentications.java"))
        .batch(TEST_SOURCE, testDestination.append(DOMAIN))
          .addTemplate("RolesAccessesFixture.java")
          .addTemplate("RolesAccessesTest.java")
          .addTemplate("ActionTest.java")
          .and()
        .and()
      .build();
    // @formatter:on
  }
}
