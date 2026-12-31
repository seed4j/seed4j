package com.seed4j.modules.server.springboot.mvc.security.oauth2.okta;

import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.api.Seed4JModule.to;
import static com.seed4j.modules.server.springboot.common.SpringBootProperties.SPRING_MAIN;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentation;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.javaproperties.ApplicationPropertiesFile;
import com.seed4j.api.javaproperties.PropertyValue;
import com.seed4j.api.properties.Seed4JModuleProperties;

class OAuth2OktaModuleFactory {

  private static final Seed4JSource SOURCE = from("server/springboot/mvc/security/oauth2/okta");

  private static final ApplicationPropertiesFile OKTA_PROPERTIES = SPRING_MAIN.profile("okta");

  private static final String OKTA_CLIENT_ID_PROPERTY = "oktaClientId";
  private static final String OKTA_DOMAIN_PROPERTY = "oktaDomain";
  private static final String OKTA_SHELL_SCRIPT = "okta.sh";

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .with(documentation(documentationTitle("Okta"), SOURCE.template("documentation/okta.md")))
      .gitIgnore()
        .comment("OAuth 2.0")
        .pattern(OKTA_SHELL_SCRIPT)
        .and()
      .files()
        .add(SOURCE.file(OKTA_SHELL_SCRIPT), to(OKTA_SHELL_SCRIPT))
        .add(SOURCE.file("documentation/images/security-add-claim.png"), to("documentation/images/security-add-claim.png"))
        .and()
      .applicationProperties(OKTA_PROPERTIES)
        .set(propertyKey("spring.security.oauth2.client.provider.oidc.issuer-uri"), issuerUri(properties))
        .set(propertyKey("spring.security.oauth2.client.registration.oidc.client-id"), clientId(properties))
        .and()
      .build();
    // @formatter:on
  }

  private static PropertyValue issuerUri(Seed4JModuleProperties properties) {
    return propertyValue("https://" + properties.getString(OKTA_DOMAIN_PROPERTY) + "/oauth2/default");
  }

  private static PropertyValue clientId(Seed4JModuleProperties properties) {
    return propertyValue(properties.getString(OKTA_CLIENT_ID_PROPERTY));
  }
}
