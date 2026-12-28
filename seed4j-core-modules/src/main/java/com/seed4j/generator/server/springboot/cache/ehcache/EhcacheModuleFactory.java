package com.seed4j.generator.server.springboot.cache.ehcache;

import static com.seed4j.api.Seed4JModule.Seed4JModuleBuilder;
import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.javaDependency;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.api.Seed4JModule.to;
import static com.seed4j.api.Seed4JModule.toSrcMainJava;
import static com.seed4j.api.Seed4JModule.toSrcTestJava;
import static com.seed4j.generator.server.springboot.common.domain.SpringBootLoggers.springMainLogger;
import static com.seed4j.generator.server.springboot.common.domain.SpringBootLoggers.springTestLogger;
import static com.seed4j.generator.server.springboot.common.domain.SpringBootProperties.SPRING_MAIN;

import com.seed4j.api.LogLevel;
import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JDestination;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.properties.Seed4JModuleProperties;

class EhcacheModuleFactory {

  private static final Seed4JSource SOURCE = from("server/springboot/cache/ehcache");

  private static final Seed4JSource MAIN_SOURCE = SOURCE.append("main");
  private static final Seed4JSource TEST_SOURCE = SOURCE.append("test");

  private static final String EHCACHE_GROUP = "org.ehcache";

  private static final String CACHE_SECONDARY = "wire/cache/infrastructure/secondary";

  Seed4JModule buildJavaConfigurationModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    String packagePath = properties.packagePath();
    Seed4JDestination mainDestination = toSrcMainJava().append(packagePath).append(CACHE_SECONDARY);
    Seed4JDestination testDestination = toSrcTestJava().append(packagePath).append(CACHE_SECONDARY);

    // @formatter:off
    return commonEHCacheModuleBuilder(properties)
      .files()
        .add(MAIN_SOURCE.template("JavaCacheConfiguration.java"), mainDestination.append("CacheConfiguration.java"))
        .add(MAIN_SOURCE.template("EhcacheProperties.java"), mainDestination.append("EhcacheProperties.java"))
        .nullMarkedJavaPackage(mainDestination)
        .add(TEST_SOURCE.template("JavaCacheConfigurationIT.java"), testDestination.append("CacheConfigurationIT.java"))
        .add(TEST_SOURCE.template("CacheConfigurationTest.java"), testDestination.append("CacheConfigurationTest.java"))
        .and()
      .applicationProperties(SPRING_MAIN)
        .set(propertyKey("application.cache.ehcache.max-entries"), propertyValue(100))
        .set(propertyKey("application.cache.ehcache.time-to-live-seconds"), propertyValue(3600))
        .and()
      .build();
    // @formatter:on
  }

  Seed4JModule buildXmlConfigurationModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return commonEHCacheModuleBuilder(properties)
      .files()
        .add(SOURCE.file("resources/ehcache.xml"), to("src/main/resources/config/ehcache/ehcache.xml"))
        .and()
      .applicationProperties(SPRING_MAIN)
        .set(propertyKey("spring.cache.jcache.config"), propertyValue("classpath:config/ehcache/ehcache.xml"))
        .and()
      .build();
    // @formatter:on
  }

  private Seed4JModuleBuilder commonEHCacheModuleBuilder(Seed4JModuleProperties properties) {
    // @formatter:off
    return moduleBuilder(properties)
      .javaDependencies()
        .addDependency(groupId("javax.cache"), artifactId("cache-api"))
        .addDependency(javaDependency().groupId(EHCACHE_GROUP).artifactId("ehcache").classifier("jakarta").build())
        .and()
      .with(springMainLogger(EHCACHE_GROUP, LogLevel.WARN))
      .with(springTestLogger(EHCACHE_GROUP, LogLevel.WARN));
    // @formatter:on
  }
}
