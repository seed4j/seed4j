package com.seed4j.generator.server.javatool.memoizer;

import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.toSrcMainJava;
import static com.seed4j.api.Seed4JModule.toSrcTestJava;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JDestination;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.properties.Seed4JModuleProperties;

class JavaMemoizersModuleFactory {

  private static final Seed4JSource SOURCE = from("server/javatool/memoizers");
  private static final Seed4JSource MAIN_SOURCE = SOURCE.append("main");
  private static final Seed4JSource TEST_SOURCE = SOURCE.append("test");

  private static final String DOMAIN = "domain";
  private static final String COMMON_DOMAIN = "shared/memoizer";

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    String packagePath = properties.packagePath();

    Seed4JDestination mainDestination = toSrcMainJava().append(packagePath).append(COMMON_DOMAIN);
    Seed4JDestination testDestination = toSrcTestJava().append(packagePath).append(COMMON_DOMAIN);

    // @formatter:off
    return moduleBuilder(properties)
      .files()
        .add(SOURCE.template("package-info.java"), mainDestination.append("package-info.java"))
        .nullMarkedJavaPackage(mainDestination.append(DOMAIN))
        .add(MAIN_SOURCE.template("Memoizers.java"), mainDestination.append(DOMAIN).append("Memoizers.java"))
        .add(TEST_SOURCE.template("MemoizersTest.java"), testDestination.append(DOMAIN).append("MemoizersTest.java"))
        .and()
      .build();
    // @formatter:on
  }
}
