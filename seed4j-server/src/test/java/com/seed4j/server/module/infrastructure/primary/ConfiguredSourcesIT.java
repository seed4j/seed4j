package com.seed4j.server.module.infrastructure.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.engine.Seed4JEngine;
import com.seed4j.engine.source.Seed4JModuleSourceId;
import com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug;
import com.seed4j.server.IntegrationTest;
import com.seed4j.server.Seed4JApp;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URLClassLoader;
import java.nio.file.Path;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
@IntegrationTest
class ConfiguredSourcesIT {

  private static final Seed4JModuleSlug INIT = new Seed4JModuleSlug("init");
  private static final String PROVIDERS = "META-INF/services/com.seed4j.api.resource.Seed4JModuleResourceProvider";

  @TempDir
  private static Path cache;

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private Seed4JEngine engine;

  @DynamicPropertySource
  static void sources(DynamicPropertyRegistry registry) {
    registry.add("seed4j.sources-from-classpath", () -> "false");
    registry.add("seed4j.sources[0].path", () -> codeSource(Seed4JCoreModuleSlug.class));
    registry.add("seed4j.sources[0].dependencies[0]", () -> codeSource(StringUtils.class));
    registry.add("seed4j.sources[0].dependencies[1]", () -> codeSource(NullMarked.class));
    registry.add("seed4j.sources-resolution.cache-folder", () -> cache.toString());
  }

  @Test
  void shouldListModulesOfConfiguredSource() throws Exception {
    mockMvc
      .perform(get("/api/modules"))
      .andExpect(status().isOk())
      .andExpect(content().string(containsString("\"slug\":\"init\"")));

    assertThat(engine.modules().source(INIT)).isEqualTo(new Seed4JModuleSourceId(realPath(codeSource(Seed4JCoreModuleSlug.class))));
    assertThat(engine.modules().get(INIT).factory().getClass().getClassLoader()).isNotSameAs(ConfiguredSourcesIT.class.getClassLoader());
  }

  @Test
  void shouldCloseEngineWithContext() {
    ConfigurableApplicationContext context = new SpringApplicationBuilder(Seed4JApp.class)
      .web(WebApplicationType.NONE)
      .properties(
        "seed4j.sources-from-classpath=false",
        "seed4j.sources[0].path=" + codeSource(Seed4JCoreModuleSlug.class),
        "seed4j.sources[0].dependencies[0]=" + codeSource(StringUtils.class),
        "seed4j.sources[0].dependencies[1]=" + codeSource(NullMarked.class)
      )
      .run();
    URLClassLoader loader = (URLClassLoader) context.getBean(Seed4JEngine.class).modules().get(INIT).factory().getClass().getClassLoader();
    assertThat(loader.findResource(PROVIDERS)).isNotNull();

    context.close();

    assertThat(loader.findResource(PROVIDERS)).isNull();
  }

  private static String codeSource(Class<?> type) {
    try {
      return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
    } catch (URISyntaxException e) {
      throw new IllegalStateException(e);
    }
  }

  private static String realPath(String path) {
    try {
      return Path.of(path).toRealPath().toString();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
